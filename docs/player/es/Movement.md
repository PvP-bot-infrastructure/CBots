# movimiento

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
/cbot jump <bot>
/cbot rotate <bot> <yaw> [pitch]
```

## Caminando

`walk` comienza a mover el bot en una de las cuatro direcciones relativas a donde mira.

- `ticks` es la duración en ticks del juego. 20 tics = 1 segundo.
- Sin `ticks` el bot camina hasta `/cbot walk <bot> stop`.
- Iniciar una nueva dirección reemplaza la actual.
- Caminar no cambia la dirección de la mirada.

## corriendo

```text
/cbot walk <bot> sprint true
/cbot walk <bot> sprint false
```

El sprint afecta la caminata posterior. `true`/`on` lo habilita, `false`/`off` lo deshabilita. Correr es
requerido para el daño cinético de la lanza.

## Saltando

```text
/cbot jump <bot>
```

Hace que el robot salte. Un salto no detiene el caminar, por lo que se puede aprovechar para subir escalones en movimiento.

## Girando

```text
/cbot rotate <bot> <yaw> [pitch]
```

- `yaw` — dirección horizontal de `-180` a `180`: `0` = sur, `90` = oeste, `180` = norte,
  `-90` = este.
- `pitch` — dirección vertical desde `-90` (arriba) a `90` (abajo). Sin él se mantiene el tono actual.

La rotación se aplica inmediatamente y se utiliza mediante ataques y uso de elementos. El robot nunca apunta a su
propio.

## Ejemplo

Camine hacia adelante durante dos segundos mientras corre, luego salte:

```text
/cbot walk Explorer sprint true
/cbot walk Explorer forward 40
/cbot jump Explorer
```

Detenga todos los bots en la dimensión:

```text
/cbot walk @a stop
```
