# Инвентарь

## Горячая панель

```text
/cbot slot <bot> <0-8>
```

Выбор слота панели быстрого доступа. `0` — самый левый слот, `8` — самый правый, точно так же, как и цифровые клавиши.
в клиенте.

Модификаторы атрибутов предметов бота (урон атаки, скорость атаки, скорость передвижения и т. д.) обновляются
следующий тик. Если они вам нужны немедленно, используйте API `applyEquipmentChanges` — см.
[документы/dev](../../dev/ru/README.md).

## Удаление предметов

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Удаляет один предмет из выбранной стопки или всю стопку с помощью `all`. Выпавшие предметы ведут себя как
обычный игрок падает и его можно подобрать.

## Дарение предметов

Используйте обычные ванильные команды. `/give` помещает предметы в первый свободный слот инвентаря:

```text
/give <bot> minecraft:diamond_sword
/give <bot> minecraft:bread 16
```

Чтобы поместить предмет в определенный слот, используйте `/item replace`:

```text
/item replace entity <bot> hotbar.0 with minecraft:diamond_sword
/item replace entity <bot> hotbar.1 with minecraft:golden_apple 16
```

Слоты для оборудования:

```text
/item replace entity <bot> weapon.mainhand with minecraft:mace
/item replace entity <bot> weapon.offhand with minecraft:shield
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
```

## Поведение инвентаря

- Боты спавнятся с пустым инвентарем.
- У них обычный инвентарь на 36 ячеек, и они могут подбирать предметы.
- Предметы сохраняют атрибуты, долговечность и чары.
- Инвентарь сохраняется при отключении бота, как у обычного игрока.
- Боты голодны и могут есть с помощью [`/cbot use`](Combat.md#use-items).
