# FAQ

## Müssen Spieler einen Mod installieren?

Nein. CBots ist nur serverseitig. Vanilla-Kunden können beitreten und die Bots sehen.

## Erscheinen Bots in der Tab-Liste?

Ja. Bots sind echte `ServerPlayer`-Entitäten und erscheinen daher in der Tab-Liste und in `/list`.

## Zählen Bots auf das Spielerlimit?

Ja. Bots belegen Spielerplätze, genau wie echte Spieler.

## Werden Bots gespeichert?

Ja. Das Inventar, die Position, der Gesundheitszustand und andere Daten eines Bots werden auch dann gespeichert, wenn die Verbindung getrennt wird
so wie bei einem normalen Spieler. Wenn ein Bot stirbt, trennt er die Verbindung nach einer Sekunde und erscheint nicht wieder
von selbst.

## Wie bringe ich einen Bot dazu, etwas anzusehen?

Verwenden Sie `/cbot rotate <bot> <yaw> [pitch]`. Der Bot zielt nie automatisch.

## Warum macht `attack` nichts?

Häufige Gründe:

- Kein Ziel vor dem Bot oder außerhalb der Angriffsreichweite.
- Der Bot verwendet einen Gegenstand (essen, trinken, blockieren).
- Die Abklingzeit des Angriffs ist im `constantly`-Modus nicht bereit.
- Der Bot trägt keine Waffe, die angreifen kann.

Drehen Sie zuerst den Bot und greifen Sie dann an.

## Warum schlägt der Streitkolbenschlag fehl?

Der Schlag erfordert einen Streitkolben in der Haupthand, ein gültiges Ziel in Reichweite und das Fadenkreuz auf dieses Ziel.
Wählen Sie den Streitkolben-Slot aus, drehen Sie den Bot und führen Sie dann `/cbot attack <bot> smash` aus.

## Wie entferne ich alle Bots?

```text
/cbot remove @a
```

`@a` entfernt alle Bots in Ihrer aktuellen Dimension. Verwenden Sie genaue Namen für Bots in anderen Dimensionen.

## Kann ich `@a` in anderen Befehlen verwenden?

Die Selektoren in dieser Dokumentation gehören zu `/cbot`. Vanilla-Befehle haben ihre eigenen Selektoren
und kann auch auf Bots abzielen, da Bots Spieler sind.

## Müssen Bots OP sein?

Nein. Sie benötigen OP (Berechtigungsstufe 2), um `/cbot` auszuführen. Bots führen keine Befehle aus.

## Warum blieb der Bot stehen?

Die Dauer von `ticks` ist abgelaufen oder sie wurde mit `/cbot walk <bot> stop` gestoppt.

## Warum bewegt sich der Bot nicht, wenn er angreift?

Mit Absicht. Angriffe nutzen nur die aktuelle Blickrichtung. Gehen und Angreifen sind also unabhängig voneinander
Sie können mit `/cbot walk` loslaufen und gleichzeitig angreifen.

## Welche Minecraft-Version ist erforderlich?

Minecraft **26.3** mit Fabric Loader und Fabric API auf dem Server.

## Wo ist die API-Dokumentation?

Entwickler finden es in [docs/dev](../../dev/de/README.md).
