# Befehle

Alle Befehle beginnen mit `/cbot` und erfordern Berechtigungsstufe 2 (Gamemasters / OP).

Überall dort, wo `<bot>` akzeptiert wird, können Sie einen Bot-Namen oder einen Selektor verwenden – siehe [Selektoren](Selectors.md).

| Befehl | Was es tut |
| --- | --- |
| `/cbot spawn <name>` | Einen Bot erzeugen |
| `/cbot remove <bot>` | Einen oder mehrere Bots entfernen |
| `/cbot attack <bot> ...` | Klicken Sie mit der linken Maustaste |
| `/cbot use <bot> ...` | Klicken Sie mit der rechten Maustaste |
| `/cbot walk <bot> ...` | Gehen, anhalten oder Sprint umschalten |
| `/cbot jump <bot>` | Springen |
| `/cbot rotate <bot> <yaw> [pitch]` | Legen Sie die Blickrichtung fest |
| `/cbot slot <bot> <0-8>` | Wählen Sie einen Hotbar-Slot |
| `/cbot drop <bot> [all]` | Einen Artikel ablegen |
| `/cbot info <bot>` | Den Status des Bots drucken |

## Spawn

```text
/cbot spawn <name>
```

Erstellt einen Bot an Ihrer Position und Rotation. Namen müssen 1–16 Zeichen lang sein: Buchstaben, Ziffern oder
Unterstrich und darf nicht von einem anderen Spieler oder Bot verwendet werden.

Bots erscheinen als Überlebensspieler mit voller Gesundheit, vollem Hunger und leerem Inventar.

## Entfernen

```text
/cbot remove <bot>
```

Trennt den Bot, sendet die Meldung „Spiel verlassen“ und entfernt ihn aus der Bot-Liste und der Tab-Liste.
Bots trennen sich auch eine Sekunde nach dem Tod von selbst.

## Angriff

```text
/cbot attack <bot> once
/cbot attack <bot> interval [seconds]
/cbot attack <bot> constantly
/cbot attack <bot> smash
/cbot attack <bot> stop
```

- `once` – ein Linksklick auf das nächste Häkchen.
- `interval [seconds]` – ein Klick alle `seconds` (Standard `1`).
- `constantly` – klickt auf die Abklingzeit des Vanilla-Angriffs, während sich ein Ziel im Vordergrund befindet.
- `smash` – führt sofort einen Streitkolbenschlag aus.
- `stop` – stoppt den Angriff.

Der Bot dreht sich nie um oder geht selbstständig. Zielen Sie zuerst mit `/cbot rotate`.

## Verwendung

```text
/cbot use <bot> once
/cbot use <bot> interval [seconds]
/cbot use <bot> constantly
/cbot use <bot> stop
```

Rechtsklick: essen, trinken, schießen, mit einem Schild blocken, einen Block platzieren und so weiter. Während der Bot ist
Wenn man einen Gegenstand benutzt, greift er nicht an. `stop` bricht auch die aktuelle Nutzung ab.

## Gehen

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
```

Beginnt oder stoppt zu laufen. `ticks` ist die Dauer in Spiel-Ticks (20 Ticks = 1 Sekunde); ohne es
Der Bot läuft bis `stop`. `sprint` schaltet Sprinten für späteres Gehen um.

Die Richtungen beziehen sich auf die Blickrichtung des Bots.

## Springen

```text
/cbot jump <bot>
```

Lässt den Bot springen. Nützlich zum Erklimmen von Blockstufen oder zum Ausweichen.

## Drehen

```text
/cbot rotate <bot> <yaw> [pitch]
```

Legt die Richtung fest, in die der Bot schaut.

- `yaw` ist horizontal, von `-180` bis `180`. `0` = Süden, `90` = Westen, `180` = Norden,
  `-90` = Osten.
- `pitch` ist vertikal, von `-90` (oben) bis `90` (unten). Ohne sie bleibt die aktuelle Tonhöhe erhalten.

## Steckplatz

```text
/cbot slot <bot> <0-8>
```

Wählt einen Hotbar-Slot aus. Gegenstandsattributmodifikatoren (Angriffsschaden, Angriffsgeschwindigkeit usw.) werden aktualisiert
nächsten Haken, genau wie das Drücken einer Hotbar-Taste im Client.

## Drop

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Löscht ein Element vom ausgewählten Stapel oder den gesamten Stapel mit `all`.

##Info

```text
/cbot info <bot>
```

Druckt den Zustand des Bots: Verwendung des Gegenstands, Sprinten, Geschwindigkeit, Bewegung, Bodenzustand und Falldistanz.
Nützlich zur Überprüfung des Verhaltens von Speeren und Streitkolben.
