# API CBots

Публичный API для управления фальшивыми игроками CBots из других модов Fabric.

- Minecraft **26.3**, Загрузчик Fabric + API Fabric
- Точка входа: `ru.stepan1411.cbots.api.CbotApi` (статические методы)
- Только на стороне сервера — API манипулирует объектами `ServerPlayer`, поэтому он должен работать на сервере.

## Содержание

1. [Обзор и темы](README.md) — эта страница
2. [Поиск и жизненный цикл](lookup-and-lifecycle.md)
3. [Немедленные действия](actions.md)
4. [Движение и вращение](movement.md)
5. [Режимы повторения](modes.md)
6. [Инвентарь и атрибуты](inventory-and-attributes.md)
7. [Примеры](examples.md)
8. [Примечания и ограничения](notes.md)

---

## Потоки и тики

Состояние сущности в Minecraft принадлежит потоку сервера. Вызов методов API из кода, который уже
там запускаются: обработчики команд, тиковые события сервера, обработчики пакетов или отправляется ваш собственный код.
вернемся к ветке сервера.

API **никогда не планирует работу на более поздний период**. Каждый метод действия выполняет свою работу немедленно.
в вызывающем потоке:

- `attack`, `use`, `smash`, `rotate`, `drop`, `swapHands`, `selectSlot`, `applyEquipmentChanges`
  и помощники `...WithSlot` выполняются сразу.
- `jump` и `walk` записывают только ввод; фактическое движение применяется при следующем движении бота
  тик, точно так же, как удерживаемая клавиша на реальном клиенте.

Если вы находитесь в другом потоке, отправьте его на сервер самостоятельно, например, с помощью
`server.execute(() -> CbotApi.attack(bot))` и помните, что поставленная в очередь задача запускается во время
обработка задач сервера.

---

## Быстрый старт

```java
import ru.stepan1411.cbots.api.CbotApi;
import ru.stepan1411.cbots.bot.CbotPlayer;

CbotPlayer bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
CbotApi.rotate(bot, 90.0F, 0.0F);
CbotApi.attack(bot);          // one left click, immediately
CbotApi.remove(bot);          // disconnect and forget the bot
```

---

Далее: [Поиск и жизненный цикл](lookup-and-lifecycle.md)
