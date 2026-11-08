# Movimiento y rotación

[Volver a la descripción general de API](README.md)

```java
public static void rotate(CbotPlayer bot, float yaw, float pitch)
public static void jump(CbotPlayer bot)
public static void walk(CbotPlayer bot, WalkDirection direction, int ticks)
public static void stopWalking(CbotPlayer bot)
public static void setSprint(CbotPlayer bot, boolean sprint)
```

| Método | Descripción |
| --- | --- |
| `rotate(bot, yaw, pitch)` | Establece la guiñada, el cabeceo, la guiñada de la cabeza y la guiñada del cuerpo inmediatamente. |
| `jump(bot)` | Mantiene la entrada de salto durante algunos tics (como tocar saltar). |
| `walk(bot, direction, ticks)` | Comienza a caminar. `ticks <= 0` camina hasta que se detiene. |
| `stopWalking(bot)` | Borra la entrada de movimiento inmediatamente. |
| `setSprint(bot, sprint)` | Activa o desactiva la carrera de velocidad mientras caminas. |

valores `WalkDirection`: `FORWARD`, `BACKWARD`, `LEFT`, `RIGHT`.

`rotate` y `stopWalking` son inmediatos. `jump` y `walk` solo registran la entrada: el bot aplica
en su siguiente tic de movimiento, como un cliente real con las teclas retenidas.

Se permite correr mientras se carga un arma cinética (lanza), que es necesaria para la lanza cinética.
daño.

---

Siguiente: [Modos de repetición](modes.md)
