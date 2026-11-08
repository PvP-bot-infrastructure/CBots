# Comandos

Todos los comandos comienzan con `/cbot` y requieren nivel de permiso 2 (gamemasters/OP).

Siempre que se acepte `<bot>`, puede utilizar un nombre de bot o un selector; consulte [Selectores](Selectors.md).

| Comando | Qué hace |
| --- | --- |
| `/cbot spawn <name>` | Generar un robot |
| `/cbot remove <bot>` | Eliminar uno o más bots |
| `/cbot attack <bot> ...` | Clic izquierdo |
| `/cbot use <bot> ...` | Haga clic derecho |
| `/cbot walk <bot> ...` | Caminar, detener o alternar sprint |
| `/cbot jump <bot>` | Saltar |
| `/cbot rotate <bot> <yaw> [pitch]` | Establecer la dirección de la mirada |
| `/cbot slot <bot> <0-8>` | Seleccione una ranura de la barra de acceso rápido |
| `/cbot drop <bot> [all]` | Suelta un artículo |
| `/cbot info <bot>` | Imprime el estado del bot |

## engendrar

```text
/cbot spawn <name>
```

Crea un bot en tu posición y rotación. Los nombres deben tener entre 1 y 16 caracteres: letras, dígitos o
guión bajo y no debe ser utilizado por otro jugador o bot.

Los bots aparecen como jugadores de supervivencia con plena salud, hambre y un inventario vacío.

## Eliminar

```text
/cbot remove <bot>
```

Desconecta el bot, transmite "abandonó el juego" y lo elimina de la lista de bots y de la lista de pestañas.
Los robots también se desconectan solos un segundo después de la muerte.

## Ataque

```text
/cbot attack <bot> once
/cbot attack <bot> interval [seconds]
/cbot attack <bot> constantly
/cbot attack <bot> smash
/cbot attack <bot> stop
```

- `once`: un clic izquierdo en la siguiente marca.
- `interval [seconds]`: un clic cada `seconds` (predeterminado `1`).
- `constantly`: hace clic en el tiempo de reutilización del ataque básico mientras un objetivo está al frente.
- `smash`: realiza un golpe de maza inmediatamente.
- `stop` — deja de atacar.

El robot nunca gira ni camina solo. Apunta primero con `/cbot rotate`.

## Uso

```text
/cbot use <bot> once
/cbot use <bot> interval [seconds]
/cbot use <bot> constantly
/cbot use <bot> stop
```

Haz clic derecho: come, bebe, dispara, bloquea con un escudo, coloca un bloque, etc. Mientras el robot está
usando un elemento que no ataca. `stop` también cancela el uso actual.

## Caminar

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
```

Comienza o deja de caminar. `ticks` es la duración en ticks del juego (20 ticks = 1 segundo); sin eso
el bot camina hasta `stop`. `sprint` alterna entre correr y caminar más tarde.

Las direcciones son relativas a la dirección de mirada del robot.

## saltar

```text
/cbot jump <bot>
```

Hace que el robot salte. Útil para subir escalones de un bloque o esquivar.

## Girar

```text
/cbot rotate <bot> <yaw> [pitch]
```

Establece la dirección en la que mira el bot.

- `yaw` es horizontal, de `-180` a `180`. `0` = sur, `90` = oeste, `180` = norte,
  `-90` = este.
- `pitch` es vertical, desde `-90` (arriba) hasta `90` (abajo). Sin él se mantiene el tono actual.

## Ranura

```text
/cbot slot <bot> <0-8>
```

Selecciona una ranura de la barra de acceso rápido. Los modificadores de atributos de elementos (daño de ataque, velocidad de ataque, ...) se actualizan en el
siguiente tic, como presionar una tecla de la barra de acceso rápido en el cliente.

## soltar

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Elimina un elemento de la pila seleccionada o toda la pila con `all`.

## Información

```text
/cbot info <bot>
```

Imprime el estado del robot: uso del elemento, carrera, velocidad, movimiento, estado del suelo y distancia de caída.
Útil para comprobar el comportamiento de lanzas y mazas.
