# Modos de repetición

[Volver a la descripción general de API](README.md)

Para un comportamiento continuo, establezca un modo; el bot lo repite desde su propio tick.

```java
public static void setAttackMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
public static void setUseMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
```

`ActionMode` valores:

| Modo | Comportamiento |
| --- | --- |
| `ONCE` | Realiza la acción en el siguiente tick y luego vuelve a `STOP`. |
| `INTERVAL` | Se repite cada `intervalSeconds` segundos (redondeado a al menos 1 tick). |
| `CONSTANTLY` | Se repite tan rápido como lo permite Vanilla (tiempo de reutilización del ataque/retraso de 4 clics con el botón derecho). |
| `STOP` | Detiene el modo. Para `use`, también detiene el uso del elemento actual. |

El argumento `intervalSeconds` se ignora a menos que el modo sea `INTERVAL`. Estos modos son los únicos
Operaciones API impulsadas intencionalmente por ticks; use `attack` / `use` cuando necesite un solo
clic inmediato.

---

Siguiente: [Inventario y atributos](inventory-and-attributes.md)
