# Инвентарь и атрибуты

[Вернуться к обзору API](README.md)

```java
public static void selectSlot(CbotPlayer bot, int slot)
public static void swapHands(CbotPlayer bot)
public static void applyEquipmentChanges(CbotPlayer bot)
public static void attackWithSlot(CbotPlayer bot, int slot)
public static void useWithSlot(CbotPlayer bot, int slot)
```

| Метод | Описание |
| --- | --- |
| `selectSlot(bot, slot)` | Выбирает слот панели быстрого доступа `0-8`. Только меняет выбор; Модификаторы атрибутов элемента обновляются при следующем тике, как настоящая клавиша горячей панели. |
| `swapHands(bot)` | Меняет местами основную и дополнительную руку точно так же, как ванильное действие `SWAP_ITEM_WITH_OFFHAND`, а затем немедленно обновляет атрибуты. |
| `applyEquipmentChanges(bot)` | Теперь принудительно определяет стандартное оборудование: модификаторы атрибутов предметов, эффекты местоположения чар и пакет оборудования. |
| `attackWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `attack`, все за один вызов. |
| `useWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `use`, все за один вызов. |

---

## Замена атрибутов

Ваниль применяет модификаторы атрибутов предметов (урон атаки, скорость атаки, скорость движения и т. д.) один раз.
за тик. Это означает, что замена панели быстрого доступа с последующей атакой в том же тике все равно будет использовать старую
характеристики оружия.

`applyEquipmentChanges` немедленно вызывает то же самое обнаружение стандартного оборудования, поэтому новый
модификаторы находятся на месте перед следующим действием:

```java
CbotPlayer bot = CbotApi.getBot("TestBot");

// Slot 0: stick, slot 1: diamond sword
CbotApi.attackWithSlot(bot, 1);   // switches to the sword, applies its modifiers, then attacks
```

Используйте детали по отдельности, когда вам нужно больше контроля:

```java
CbotApi.selectSlot(bot, 1);
CbotApi.applyEquipmentChanges(bot);
// attributes are up to date here
CbotApi.attack(bot);
```

`swapHands` уже включает обновление атрибута, поскольку стандартное действие по обмену руками
обычно за ним следует галочка.

---

Далее: [Примеры](examples.md)
