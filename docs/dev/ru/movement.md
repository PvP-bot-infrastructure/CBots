# Движение и вращение

[Вернуться к обзору API](README.md)

```java
public static void rotate(CbotPlayer bot, float yaw, float pitch)
public static void jump(CbotPlayer bot)
public static void walk(CbotPlayer bot, WalkDirection direction, int ticks)
public static void stopWalking(CbotPlayer bot)
public static void setSprint(CbotPlayer bot, boolean sprint)
```

| Метод | Описание |
| --- | --- |
| `rotate(bot, yaw, pitch)` | Немедленно устанавливает рысканье, тангаж, рысканье головы и тело. |
| `jump(bot)` | Удерживает ввод прыжка в течение нескольких тиков (например, прыжок при нажатии). |
| `walk(bot, direction, ticks)` | Начинает ходить. `ticks <= 0` идет, пока не остановится. |
| `stopWalking(bot)` | Немедленно очищает ввод данных о движении. |
| `setSprint(bot, sprint)` | Включает или отключает спринт во время ходьбы. |

Значения `WalkDirection`: `FORWARD`, `BACKWARD`, `LEFT`, `RIGHT`.

`rotate` и `stopWalking` являются немедленными. `jump` и `walk` записывают только ввод — применяется бот
он при следующем тике движения, как настоящий клиент с удержанными ключами.

Разрешен спринт во время зарядки кинетического оружия (копья), необходимого для кинетического копья.
ущерб.

---

Далее: [Режимы повторения](modes.md)
