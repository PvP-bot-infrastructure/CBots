# API de CBots

API pública para controlar jugadores falsos CBots de otras modificaciones de Fabric.

- Minecraft **26.3**, Cargador de tela + API de tela
- Punto de entrada: `ru.stepan1411.cbots.api.CbotApi` (métodos estáticos)
- Solo del lado del servidor: la API manipula entidades `ServerPlayer`, por lo que debe ejecutarse en el servidor

## Contenidos

1. [Descripción general y subprocesos](README.md) — esta página
2. [Búsqueda y ciclo de vida](lookup-and-lifecycle.md)
3. [Acciones inmediatas](actions.md)
4. [Movimiento y rotación](movement.md)
5. [Modos de repetición](modes.md)
6. [Inventario y atributos](inventory-and-attributes.md)
7. [Ejemplos](examples.md)
8. [Notas y limitaciones](notes.md)

---

## Enhebrado y garrapatas

El estado de la entidad en Minecraft pertenece al hilo del servidor. Llame a métodos API desde código que ya
se ejecuta allí: controladores de comandos, eventos de tick del servidor, controladores de paquetes o su propio código enviado
volver al hilo del servidor.

La API **nunca programa el trabajo para un tick posterior**. Cada método de acción hace su trabajo inmediatamente.
en el hilo de llamadas:

- `attack`, `use`, `smash`, `rotate`, `drop`, `swapHands`, `selectSlot`, `applyEquipmentChanges`
  y los ayudantes `...WithSlot` se ejecutan de inmediato.
- `jump` y `walk` solo registran la entrada; el movimiento real es aplicado por el siguiente movimiento del robot
  tick, exactamente como una clave retenida en un cliente real.

Si está en otro hilo, envíelo usted mismo al servidor, por ejemplo con
`server.execute(() -> CbotApi.attack(bot))`, y recuerde que la tarea en cola se ejecuta durante
procesamiento de tareas del servidor.

---

## Inicio rápido

```java
import ru.stepan1411.cbots.api.CbotApi;
import ru.stepan1411.cbots.bot.CbotPlayer;

CbotPlayer bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
CbotApi.rotate(bot, 90.0F, 0.0F);
CbotApi.attack(bot);          // one left click, immediately
CbotApi.remove(bot);          // disconnect and forget the bot
```

---

Siguiente: [Búsqueda y ciclo de vida](lookup-and-lifecycle.md)
