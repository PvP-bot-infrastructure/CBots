# Búsqueda y ciclo de vida

[Volver a la descripción general de API](README.md)

## Búsqueda

```java
public static Collection<CbotPlayer> getBots()
public static CbotPlayer getBot(String name)
public static List<CbotPlayer> resolve(String selector, ServerLevel level, Vec3 sourcePosition)
```

| Método | Descripción |
| --- | --- |
| `getBots()` | Instantánea inmutable de todos los bots activos. |
| `getBot(name)` | Bot por nombre (no distingue entre mayúsculas y minúsculas), o `null` si no existe. |
| `resolve(...)` | Resuelve el nombre de un bot o uno de los selectores siguientes. Devuelve una lista vacía cuando nada coincide. |

Selectores:

| Selector | Significado |
| --- | --- |
| `@a` | Todos los bots en el nivel dado. |
| `@p` | Bot más cercano a `sourcePosition` en el nivel dado. |
| `@r` | Bot aleatorio en el nivel dado. |
| `<name>` | Nombre exacto del bot; funciona en todas las dimensiones. |

La búsqueda no se genera cuando no hay nada que coincida: `getBot` devuelve `null` y `resolve` devuelve un
lista vacía.

---

## desove

```java
public static CbotPlayer spawn(ServerLevel level, Vec3 position,
                               float yaw, float pitch, String name)
public static CbotPlayer spawn(ServerLevel level, double x, double y, double z,
                               float yaw, float pitch, String name)
```

- Los nombres deben coincidir con `[A-Za-z0-9_]{1,16}` y ser únicos entre jugadores y bots.
- `spawn` arroja `IllegalArgumentException` para un nombre no válido y `IllegalStateException` cuando
  el nombre ya está tomado.
- Los robots generados son jugadores de supervivencia con plena salud, comida y un inventario vacío.

---

## Eliminando

```java
public static void remove(CbotPlayer bot)
public static boolean remove(String name)
```

- `remove(bot)` desconecta el bot y lo elimina de la lista de bots.
- `remove(name)` devuelve `false` si no existe ningún bot con ese nombre.

Los bots también se desconectan solos un segundo después de la muerte, como un cliente que cierra el juego.

---

Siguiente: [Acciones inmediatas](actions.md)
