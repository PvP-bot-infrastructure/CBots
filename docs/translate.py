#!/usr/bin/env python3
"""
Translate the CBots documentation into locale folders.

Layout:
    docs/player/<file>.md        -> docs/player/<lang>/<file>.md
    docs/dev/<file>.md           -> docs/dev/<lang>/<file>.md
    docs/player/en/<file>.md, docs/dev/en/<file>.md  (English copies)

Features:
  * translates whole documents, not single lines (fewer API calls);
  * protects fenced code blocks, inline code and URLs from translation;
  * rewrites relative links for the extra <lang>/ directory level;
  * rate limits requests and retries with exponential backoff on 429/5xx;
  * never writes untranslated output when a request finally fails;
  * skips files that already contain a translation (use --force to redo).

Usage:
    python docs/translate.py
    python docs/translate.py --langs ru,de
    python docs/translate.py --sections player
    python docs/translate.py --files Home.md,Commands.md --force
    python docs/translate.py --dry-run
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import time
from pathlib import Path
from typing import Callable

import requests

DOCS_ROOT = Path(__file__).resolve().parent
API_URL = "https://translate.googleapis.com/translate_a/single"
SOURCE_LANG = "en"
DEFAULT_LANGS = ["ru", "de", "es", "fr", "zh-CN"]
MAX_CHARS = 4500
USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) CBotsDocsTranslator/1.0"

FENCED_CODE = re.compile(r"(?ms)^[ \t]*```[^\n]*\n.*?^[ \t]*```[ \t]*$")
INLINE_CODE = re.compile(r"`[^`\n]*`")
LINK_TARGET = re.compile(r"\]\(([^)\n]+)\)")
BARE_URL = re.compile(r"https?://[^\s)\]>]+")
PLACEHOLDER = re.compile(r"\{\{\s*CB\s*(\d+)\s*\}\}")


# ---------------------------------------------------------------------------
# Markdown protection
# ---------------------------------------------------------------------------

class Protector:
    """Replaces protected fragments with placeholders that Google keeps intact."""

    def __init__(self) -> None:
        self.fragments: list[str] = []
        self.restored: set[int] = set()

    def put(self, fragment: str) -> str:
        index = len(self.fragments)
        self.fragments.append(fragment)
        return "{{CB%d}}" % index

    def restore(self, text: str) -> str:
        def replace(match: re.Match[str]) -> str:
            index = int(match.group(1))
            if 0 <= index < len(self.fragments):
                self.restored.add(index)
                return self.fragments[index]
            return match.group(0)

        # Google occasionally adds spaces inside braces or after CB.
        previous = None
        while previous != text:
            previous = text
            text = PLACEHOLDER.sub(replace, text)
        missing = [
            "{{CB%d}}" % index
            for index in range(len(self.fragments))
            if index not in self.restored
        ]
        if missing:
            raise ValueError("translation lost protected fragments: " + ", ".join(missing))
        return text


def localize_link(target: str, section: str, lang: str) -> str:
    """Adjust a relative link for the extra locale directory level."""
    if target.startswith(("http://", "https://", "mailto:", "#", "/")):
        return target

    path, _, fragment = target.partition("#")

    if path.startswith("../"):
        rest = path[3:]
        head, _, tail = rest.partition("/")
        if tail and head in ("player", "dev"):
            # ../dev/README.md -> ../../dev/<lang>/README.md
            path = f"../../{head}/{lang}/{tail}"
        else:
            # ../README.md -> ../../README.md
            path = "../" + path
    elif path.startswith("./"):
        path = path[2:]

    return path + (("#" + fragment) if fragment else "")


def protect(text: str, section: str, lang: str) -> tuple[str, Protector]:
    protector = Protector()

    text = FENCED_CODE.sub(lambda m: protector.put(m.group(0)), text)
    text = INLINE_CODE.sub(lambda m: protector.put(m.group(0)), text)

    def link(match: re.Match[str]) -> str:
        inner = match.group(1)
        stripped = inner.strip()
        leading = inner[: len(inner) - len(inner.lstrip())]
        trailing = inner[len(inner.rstrip()) :]
        if stripped.startswith("<") and ">" in stripped:
            end = stripped.index(">") + 1
            target = stripped[1 : end - 1]
            rest = stripped[end:]
            localized = localize_link(target, section, lang)
            protected = "<" + protector.put(localized) + ">"
        else:
            parts = stripped.split(None, 1)
            target = parts[0] if parts else ""
            rest = stripped[len(target) :]
            localized = localize_link(target, section, lang)
            protected = protector.put(localized) if target else target
        return "](" + leading + protected + rest + trailing + ")"

    text = LINK_TARGET.sub(link, text)
    text = BARE_URL.sub(lambda m: protector.put(m.group(0)), text)
    return text, protector


# ---------------------------------------------------------------------------
# Translation
# ---------------------------------------------------------------------------

class Translator:
    def __init__(self, delay: float, retries: int, timeout: float) -> None:
        self.delay = delay
        self.retries = retries
        self.timeout = timeout
        self.session = requests.Session()
        self.session.headers.update({"User-Agent": USER_AGENT})
        self.last_request = 0.0

    def _wait(self) -> None:
        remaining = self.delay - (time.monotonic() - self.last_request)
        if remaining > 0:
            time.sleep(remaining)
        self.last_request = time.monotonic()

    def translate(self, text: str, lang: str) -> str:
        if not text.strip():
            return text

        chunks = split_chunks(text, MAX_CHARS)
        translated: list[str] = []
        for chunk, separator in chunks:
            if chunk.strip():
                translated.append(self._translate_chunk(chunk, lang))
            else:
                translated.append(chunk)
            translated.append(separator)
        return "".join(translated)

    def _translate_chunk(self, text: str, lang: str) -> str:
        params = {
            "client": "gtx",
            "sl": SOURCE_LANG,
            "tl": lang,
            "dt": "t",
            "q": text,
        }

        last_error: Exception | None = None
        for attempt in range(self.retries + 1):
            self._wait()
            try:
                response = self.session.get(API_URL, params=params, timeout=self.timeout)

                if response.status_code == 429:
                    raise RateLimited("HTTP 429")
                if response.status_code >= 500:
                    raise RateLimited("HTTP %d" % response.status_code)
                response.raise_for_status()

                payload = response.json()
                segments = payload[0] if payload and payload[0] else []
                result = "".join(seg[0] for seg in segments if seg and seg[0])

                if not result.strip():
                    raise ValueError("empty translation response")
                return result
            except Exception as error:  # noqa: BLE001 - retry everything network-related
                last_error = error
                if attempt >= self.retries:
                    break
                wait = min(120.0, 2.0 * (2 ** attempt))
                print(
                    "    retry %d/%d in %.0fs (%s)" % (attempt + 1, self.retries, wait, error),
                    flush=True,
                )
                time.sleep(wait)

        raise RuntimeError("translation failed: %s" % last_error)


class RateLimited(Exception):
    pass


def _hard_split_units(text: str, limit: int) -> list[tuple[str, str]]:
    pieces: list[tuple[str, str]] = []
    start = 0
    length = len(text)
    while length - start > limit:
        cut = start + limit
        for match in PLACEHOLDER.finditer(text, start):
            if match.start() < cut < match.end():
                cut = match.start() if match.start() > start else match.end()
                break
        if cut <= start:
            cut = start + limit
        pieces.append((text[start:cut], ""))
        start = cut
    pieces.append((text[start:], ""))
    return pieces


def _split_units(text: str, limit: int) -> list[tuple[str, str]]:
    if len(text) <= limit:
        return [(text, "")]
    for separator in ("\n\n", "\n", " "):
        if separator in text:
            parts = text.split(separator)
            units: list[tuple[str, str]] = []
            for index, part in enumerate(parts):
                part_sep = separator if index < len(parts) - 1 else ""
                if len(part) > limit:
                    sub = _split_units(part, limit)
                    last_body, last_sep = sub[-1]
                    sub[-1] = (last_body, last_sep + part_sep)
                    units.extend(sub)
                else:
                    units.append((part, part_sep))
            return units
    return _hard_split_units(text, limit)


def split_chunks(text: str, limit: int) -> list[tuple[str, str]]:
    """Split into chunks no larger than limit plus the separators that follow them."""
    if not text:
        return [("", "")]
    chunks: list[tuple[str, str]] = []
    current_body: str | None = None
    current_sep = ""
    for body, separator in _split_units(text, limit):
        if current_body is None:
            current_body, current_sep = body, separator
        elif len(current_body) + len(current_sep) + len(body) <= limit:
            current_body = current_body + current_sep + body
            current_sep = separator
        else:
            chunks.append((current_body, current_sep))
            current_body, current_sep = body, separator
    if current_body is not None:
        chunks.append((current_body, current_sep))
    return chunks


# ---------------------------------------------------------------------------
# File processing
# ---------------------------------------------------------------------------

def read_text(path: Path) -> str:
    return path.read_text(encoding="utf-8")


def write_text(path: Path, text: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    # Always LF, never CRLF; UTF-8 without BOM.
    path.write_text(text.replace("\r\n", "\n"), encoding="utf-8", newline="\n")


def build_output(source: str, section: str, lang: str, translate: Callable[[str], str]) -> str:
    protected, protector = protect(source, section, lang)
    translated = translate(protected)
    restored = protector.restore(translated)
    restored = restored.replace("\r\n", "\n")
    if not restored.endswith("\n"):
        restored += "\n"
    return restored


def discover_sections(root: Path) -> list[str]:
    sections = []
    for path in sorted(root.iterdir()):
        if not path.is_dir():
            continue
        if path.name in DEFAULT_LANGS or path.name == SOURCE_LANG:
            continue
        if any(path.glob("*.md")):
            sections.append(path.name)
    return sections


def main() -> int:
    parser = argparse.ArgumentParser(description="Translate the CBots documentation.")
    parser.add_argument("--langs", default=",".join(DEFAULT_LANGS),
                        help="comma separated target languages (default: %(default)s)")
    parser.add_argument("--sections", default="",
                        help="comma separated sections, e.g. player,dev (default: all)")
    parser.add_argument("--files", default="",
                        help="comma separated file names, e.g. Home.md,Commands.md (default: all)")
    parser.add_argument("--force", action="store_true",
                        help="translate even if the output already differs from English")
    parser.add_argument("--dry-run", action="store_true",
                        help="print the plan without calling the translation API")
    parser.add_argument("--delay", type=float, default=1.0,
                        help="minimum seconds between API requests (default: %(default)s)")
    parser.add_argument("--retries", type=int, default=6,
                        help="retries per request (default: %(default)s)")
    parser.add_argument("--timeout", type=float, default=60.0,
                        help="HTTP timeout in seconds (default: %(default)s)")
    args = parser.parse_args()

    languages = [lang.strip() for lang in args.langs.split(",") if lang.strip()]
    all_sections = discover_sections(DOCS_ROOT)
    sections = [s.strip() for s in args.sections.split(",") if s.strip()] or all_sections
    only_files = {f.strip() for f in args.files.split(",") if f.strip()}

    unknown = [s for s in sections if s not in all_sections]
    if unknown:
        parser.error("unknown sections: %s (available: %s)" % (", ".join(unknown), ", ".join(all_sections)))

    work: list[tuple[str, Path, str]] = []
    for section in sections:
        for source in sorted((DOCS_ROOT / section).glob("*.md")):
            if only_files and source.name not in only_files:
                continue
            for lang in languages:
                work.append((section, source, lang))

    if not work:
        print("Nothing to translate.")
        return 0

    translator = Translator(delay=args.delay, retries=args.retries, timeout=args.timeout)

    print("Sections: %s" % ", ".join(sections))
    print("Languages: %s" % ", ".join(languages))
    print("Files: %d" % len(work))
    print()

    if args.dry_run:
        for index, (section, source, lang) in enumerate(work, 1):
            print("[%d/%d] %s/%s/%s" % (index, len(work), section, lang, source.name))
        return 0

    translated_count = 0
    skipped_count = 0
    failed: list[str] = []

    for index, (section, source, lang) in enumerate(work, 1):
        target = DOCS_ROOT / section / lang / source.name
        source_text = read_text(source)
        label = "%s/%s/%s" % (section, lang, source.name)

        if target.exists() and not args.force:
            target_text = read_text(target)
            if target_text.replace("\r\n", "\n") != source_text.replace("\r\n", "\n"):
                print("[%d/%d] %s — skip (already translated)" % (index, len(work), label), flush=True)
                skipped_count += 1
                continue

        print("[%d/%d] %s" % (index, len(work), label), flush=True)
        try:
            output = build_output(source_text, section, lang, lambda text, code=lang: translator.translate(text, code))
            write_text(target, output)
            translated_count += 1
        except Exception as error:  # noqa: BLE001 - report and continue
            print("    FAILED: %s" % error, flush=True)
            failed.append(label)

    # English copies always exist and use the same localized links.
    en_count = 0
    for section in sections:
        for source in sorted((DOCS_ROOT / section).glob("*.md")):
            if only_files and source.name not in only_files:
                continue
            target = DOCS_ROOT / section / SOURCE_LANG / source.name
            write_text(target, build_output(read_text(source), section, SOURCE_LANG, lambda text: text))
            en_count += 1

    print()
    print("=" * 60)
    print("Translated: %d" % translated_count)
    print("Skipped:    %d" % skipped_count)
    print("English:    %d" % en_count)
    if failed:
        print("Failed:     %d" % len(failed))
        for item in failed:
            print("  - %s" % item)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
