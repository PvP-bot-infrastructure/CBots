# CBots documentation

## Players

- [Home](player/Home.md)
- [Commands](player/Commands.md)
- [Selectors](player/Selectors.md)
- [Combat](player/Combat.md)
- [Movement](player/Movement.md)
- [Inventory](player/Inventory.md)
- [FAQ](player/FAQ.md)

Page index: [pages.json](pages.json)

## Developers

- [API overview](dev/README.md)
- [Lookup and lifecycle](dev/lookup-and-lifecycle.md)
- [Immediate actions](dev/actions.md)
- [Movement and rotation](dev/movement.md)
- [Repeating modes](dev/modes.md)
- [Inventory and attributes](dev/inventory-and-attributes.md)
- [Examples](dev/examples.md)
- [Notes and limitations](dev/notes.md)

Page index: [dev_pages.json](dev_pages.json)

## Translations

Locales: `en`, `ru`, `de`, `es`, `fr`, `zh-CN`.

Each page is available at `player/<lang>/<page>` and `dev/<lang>/<page>`. The files directly in
`player/` and `dev/` are the English sources.

Regenerate all translations with:

```text
python docs/translate.py
```

## Project

- [Project README](../README.md)
