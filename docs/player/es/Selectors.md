# Selectores

Siempre que se acepte `<bot>`, puede utilizar un nombre de bot o un selector.

| Selector | Significado |
| --- | --- |
| `@a` | Todos los bots en tu dimensión actual |
| `@p` | Bot más cercano a la fuente del comando |
| `@r` | Bot aleatorio en tu dimensión actual |
| `<name>` | Nombre exacto del bot, cualquier dimensión |

`@p` se mide desde la fuente de comando: un jugador, un bloque de comando o la posición de la consola.
Un nombre exacto funciona en todas las dimensiones, por lo que puedes controlar un robot en el Nether desde el Overworld.

## Ejemplos

```text
/cbot attack @a constantly      # every bot in this dimension attacks
/cbot walk @a forward 40        # all bots walk forward for 2 seconds
/cbot info @p                   # state of the nearest bot
/cbot use @a stop               # stop using items on all bots
/cbot remove @r                 # remove one random bot
/cbot remove @a                 # remove all bots in this dimension
```

Si nada coincide, el comando informa `No bots matched ...`.

## Es bueno saberlo

- Los selectores solo ven bots, no jugadores reales.
- `@a` y `@r` están limitados a la dimensión de la fuente del comando.
- Se puede acceder a los bots de otras dimensiones por su nombre exacto.
- La coincidencia del selector no distingue entre mayúsculas y minúsculas.
