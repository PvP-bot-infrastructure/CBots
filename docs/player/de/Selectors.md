# Selektoren

Überall dort, wo `<bot>` akzeptiert wird, können Sie einen Bot-Namen oder einen Selektor verwenden.

| Selektor | Bedeutung |
| --- | --- |
| `@a` | Alle Bots in Ihrer aktuellen Dimension |
| `@p` | Nächster Bot zur Befehlsquelle |
| `@r` | Zufälliger Bot in Ihrer aktuellen Dimension |
| `<name>` | Exakter Bot-Name, beliebige Dimension |

`@p` wird von der Befehlsquelle aus gemessen: einem Spieler, einem Befehlsblock oder der Konsolenposition.
Ein exakter Name funktioniert dimensionsübergreifend, sodass Sie einen Bot im Nether von der Oberwelt aus steuern können.

## Beispiele

```text
/cbot attack @a constantly      # every bot in this dimension attacks
/cbot walk @a forward 40        # all bots walk forward for 2 seconds
/cbot info @p                   # state of the nearest bot
/cbot use @a stop               # stop using items on all bots
/cbot remove @r                 # remove one random bot
/cbot remove @a                 # remove all bots in this dimension
```

Wenn nichts übereinstimmt, meldet der Befehl `No bots matched ...`.

## Gut zu wissen

- Selektoren sehen nur Bots, keine echten Spieler.
- `@a` und `@r` sind auf die Dimension der Befehlsquelle beschränkt.
- Bots aus anderen Dimensionen sind über ihren genauen Namen erreichbar.
- Bei der Selektorübereinstimmung wird die Groß-/Kleinschreibung nicht beachtet.
