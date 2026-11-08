# Acciones inmediatas

[Volver a la descripción general de API](README.md)

```java
public static void attack(CbotPlayer bot)
public static boolean smash(CbotPlayer bot)
public static void use(CbotPlayer bot)
public static void drop(CbotPlayer bot, boolean wholeStack)
```

| Método | Descripción |
| --- | --- |
| `attack(bot)` | Un clic izquierdo: raycast desde la dirección de mirada actual del bot, las mismas comprobaciones que el paquete de ataque del cliente, luego un swing. |
| `smash(bot)` | Un golpe de maza. Devuelve `false` si el robot no tiene una maza, no tiene ningún objetivo dentro del alcance, etc. |
| `use(bot)` | Un clic derecho: bloque/entidad/flujo de elemento en el aire, igual que el cliente. Se ignora mientras el bot ya está usando un elemento. |
| `drop(bot, wholeStack)` | Elimina un elemento o toda la pila seleccionada cuando `wholeStack` es `true`. |

Estos métodos se ejecutan inmediatamente en el hilo de llamada. Nunca apuntan ni mueven el robot: configuran el
mire en la dirección con `rotate` primero. Para clics repetidos, consulte [Modos de repetición](modes.md).

---

Siguiente: [Movimiento y rotación](movement.md)
