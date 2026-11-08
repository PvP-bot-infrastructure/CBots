# Поиск и жизненный цикл

[Вернуться к обзору API](README.md)

## Поиск

```java
public static Collection<CbotPlayer> getBots()
public static CbotPlayer getBot(String name)
public static List<CbotPlayer> resolve(String selector, ServerLevel level, Vec3 sourcePosition)
```

| Метод | Описание |
| --- | --- |
| `getBots()` | Неизменяемый снимок всех живых ботов. |
| `getBot(name)` | Бот по имени (без учета регистра) или `null`, если он не существует. |
| `resolve(...)` | Разрешает имя бота или один из селекторов ниже. Возвращает пустой список, если ничего не соответствует. |

Селекторы:

| Селектор | Значение |
| --- | --- |
| `@a` | Все боты на данном уровне. |
| `@p` | Ближайший бот к `sourcePosition` на данном уровне. |
| `@r` | Случайный бот на данном уровне. |
| `<name>` | Точное имя бота; работает во всех измерениях. |

Поиск не выдает ошибку, если ничего не соответствует — `getBot` возвращает `null`, а `resolve` возвращает
пустой список.

---

## Нерест

```java
public static CbotPlayer spawn(ServerLevel level, Vec3 position,
                               float yaw, float pitch, String name)
public static CbotPlayer spawn(ServerLevel level, double x, double y, double z,
                               float yaw, float pitch, String name)
```

- Имена должны соответствовать `[A-Za-z0-9_]{1,16}` и быть уникальными для игроков и ботов.
- `spawn` выдает `IllegalArgumentException` при неверном имени и `IllegalStateException`, когда
  имя уже занято.
- Порожденные боты - это игроки выживания с полным здоровьем, едой и пустым инвентарем.

---

## Удаление

```java
public static void remove(CbotPlayer bot)
public static boolean remove(String name)
```

- `remove(bot)` отключает бота и удаляет его из списка ботов.
- `remove(name)` возвращает `false`, если бота с таким именем не существует.

Боты также отключаются самостоятельно через секунду после смерти, как клиент, закрывающий игру.

---

Далее: [Немедленные действия](actions.md)
