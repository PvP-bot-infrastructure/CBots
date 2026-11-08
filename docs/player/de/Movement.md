# Bewegung

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
/cbot jump <bot>
/cbot rotate <bot> <yaw> [pitch]
```

## Gehen

`walk` beginnt, den Bot in eine von vier Richtungen relativ zu seiner Blickrichtung zu bewegen.

- `ticks` ist die Dauer in Spielticks. 20 Ticks = 1 Sekunde.
- Ohne `ticks` läuft der Bot bis `/cbot walk <bot> stop`.
- Der Beginn einer neuen Richtung ersetzt die aktuelle.
- Beim Gehen ändert sich die Blickrichtung nicht.

## Sprinten

```text
/cbot walk <bot> sprint true
/cbot walk <bot> sprint false
```

Der Sprint beeinflusst das anschließende Gehen. `true`/`on` aktiviert es, `false`/`off` deaktiviert es. Sprinten ist
erforderlich für kinetischen Speerschaden.

## Springen

```text
/cbot jump <bot>
```

Lässt den Bot springen. Ein Sprung stoppt das Gehen nicht und kann daher zum Erklimmen von Stufen während der Bewegung genutzt werden.

## Rotierend

```text
/cbot rotate <bot> <yaw> [pitch]
```

- `yaw` – horizontale Richtung von `-180` nach `180`: `0` = Süden, `90` = Westen, `180` = Norden,
  `-90` = Osten.
- `pitch` – vertikale Richtung von `-90` (oben) nach `90` (unten). Ohne sie bleibt die aktuelle Tonhöhe erhalten.

Die Rotation wird sofort angewendet und von Angriffen und der Verwendung von Gegenständen genutzt. Der Bot zielt niemals darauf
besitzen.

## Beispiel

Gehen Sie beim Sprinten zwei Sekunden lang vorwärts und springen Sie dann:

```text
/cbot walk Explorer sprint true
/cbot walk Explorer forward 40
/cbot jump Explorer
```

Stoppen Sie alle Bots in der Dimension:

```text
/cbot walk @a stop
```
