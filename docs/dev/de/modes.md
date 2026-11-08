# Wiederholungsmodi

[Zurück zur API-Übersicht](README.md)

Für kontinuierliches Verhalten legen Sie einen Modus fest; Der Bot wiederholt es von seinem eigenen Tick an.

```java
public static void setAttackMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
public static void setUseMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
```

`ActionMode`-Werte:

| Modus | Verhalten |
| --- | --- |
| `ONCE` | Führt die Aktion beim nächsten Tick aus und kehrt dann zu `STOP` zurück. |
| `INTERVAL` | Wird alle `intervalSeconds` Sekunden wiederholt (auf mindestens 1 Tick gerundet). |
| `CONSTANTLY` | Wird so schnell wiederholt, wie es Vanilla zulässt (Angriffsabklingzeit / 4-Tick-Rechtsklick-Verzögerung). |
| `STOP` | Stoppt den Modus. Stoppt für `use` auch die aktuelle Verwendung des Elements. |

Das Argument `intervalSeconds` wird ignoriert, es sei denn, der Modus ist `INTERVAL`. Diese Modi sind die einzigen
API-Operationen, die absichtlich durch Ticks gesteuert werden; Verwenden Sie `attack` / `use`, wenn Sie eine einzelne benötigen
sofortiger Klick.

---

Weiter: [Inventar und Attribute](inventory-and-attributes.md)
