# Notas y limitaciones

[Volver a la descripción general de API](README.md)

- Los bots son instancias reales de `ServerPlayer`. Selectores básicos (`@a`, `@p`, `@r` en otros comandos)
  verlos como jugadores y poder apuntar a ellos.
- `CbotApi` devuelve el `CbotPlayer` real, que extiende `ServerPlayer`. puedes usar vainilla
  API directamente: `getInventory()`, `getFoodData()`, `getAttributeValue(...)`, `getUUID()`,
  `getBotName()`, y así sucesivamente.
- La API ignora los permisos de comando. Tu mod es responsable de decidir quién puede llamarlo.
- Los bots persisten como jugadores normales y se guardan cuando se desconectan.
- Un bot se desconecta un segundo después de la muerte, por lo que un bot muerto puede desaparecer entre llamadas; comprobar
  `bot.isRemoved()` o `bot.isBotDead()` si mantienes referencias disponibles.
- `attack` y `use` usan la rotación y posición actuales del bot. La API no agrega ningún
  puntería automática, búsqueda de caminos o selección de objetivos.
- Los modos de repetición continúan hasta que se cambian o hasta que el bot se desconecta.

---

[Volver a la descripción general de API](README.md) · [Volver al índice de documentación](../../README.md)
