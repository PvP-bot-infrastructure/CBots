# Actions immédiates

[Retour à la présentation de l'API](README.md)

```java
public static void attack(CbotPlayer bot)
public static boolean smash(CbotPlayer bot)
public static void use(CbotPlayer bot)
public static void drop(CbotPlayer bot, boolean wholeStack)
```

| Méthode | Descriptif |
| --- | --- |
| `attack(bot)` | Un clic gauche : raycast depuis la direction de recherche actuelle du bot, mêmes vérifications que le paquet d'attaque du client, puis un swing. |
| `smash(bot)` | Un coup de masse. Renvoie `false` si le robot ne tient pas de masse, n'a aucune cible à portée, etc. |
| `use(bot)` | Un clic droit : bloc/entité/flux d'objets en l'air, comme le client. Ignoré alors que le bot utilise déjà un élément. |
| `drop(bot, wholeStack)` | Supprime un élément ou la pile entière sélectionnée lorsque `wholeStack` est `true`. |

Ces méthodes s'exécutent immédiatement dans le thread appelant. Ils ne visent ni ne déplacent jamais le robot – définissez le
regardez d'abord la direction avec `rotate`. Pour les clics répétés, voir [Modes de répétition](modes.md).

---

Suivant : [Mouvement et rotation](movement.md)
