# Suche und Lebenszyklus

[Zurück zur API-Übersicht](README.md)

## Nachschlagen

```java
public static Collection<CbotPlayer> getBots()
public static CbotPlayer getBot(String name)
public static List<CbotPlayer> resolve(String selector, ServerLevel level, Vec3 sourcePosition)
```

| Methode | Beschreibung |
| --- | --- |
| `getBots()` | Unveränderlicher Schnappschuss aller Live-Bots. |
| `getBot(name)` | Bot nach Namen (ohne Berücksichtigung der Groß-/Kleinschreibung) oder `null`, wenn er nicht existiert. |
| `resolve(...)` | Löst einen Bot-Namen oder einen der unten aufgeführten Selektoren auf. Gibt eine leere Liste zurück, wenn nichts übereinstimmt. |

Selektoren:

| Selektor | Bedeutung |
| --- | --- |
| `@a` | Alle Bots im angegebenen Level. |
| `@p` | Nächster Bot zu `sourcePosition` im angegebenen Level. |
| `@r` | Zufälliger Bot im angegebenen Level. |
| `<name>` | Genauer Bot-Name; funktioniert dimensionübergreifend. |

Die Suche wird nicht ausgelöst, wenn nichts übereinstimmt – `getBot` gibt `null` zurück und `resolve` gibt eine zurück
leere Liste.

---

## Laichen

```java
public static CbotPlayer spawn(ServerLevel level, Vec3 position,
                               float yaw, float pitch, String name)
public static CbotPlayer spawn(ServerLevel level, double x, double y, double z,
                               float yaw, float pitch, String name)
```

– Namen müssen mit `[A-Za-z0-9_]{1,16}` übereinstimmen und für alle Spieler und Bots eindeutig sein.
- `spawn` löst `IllegalArgumentException` für einen ungültigen Namen und `IllegalStateException` aus, wenn
  Der Name ist bereits vergeben.
- Gespawnte Bots sind Überlebensspieler mit voller Gesundheit, Nahrung und leerem Inventar.

---

## Entfernen

```java
public static void remove(CbotPlayer bot)
public static boolean remove(String name)
```

- `remove(bot)` trennt die Verbindung zum Bot und löscht ihn aus der Bot-Liste.
– `remove(name)` gibt `false` zurück, wenn kein Bot mit diesem Namen existiert.

Bots trennen sich auch eine Sekunde nach dem Tod von selbst, so wie ein Client das Spiel schließt.

---

Weiter: [Sofortmaßnahmen](actions.md)
