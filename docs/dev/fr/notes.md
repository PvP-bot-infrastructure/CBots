# Remarques et limitations

[Retour à la présentation de l'API](README.md)

- Les robots sont de véritables instances de `ServerPlayer`. Sélecteurs Vanilla (`@a`, `@p`, `@r` dans d'autres commandes)
  les considérer comme des joueurs et pouvoir les cibler.
- `CbotApi` renvoie le `CbotPlayer` réel, qui étend `ServerPlayer`. Vous pouvez utiliser de la vanille
  API directement : `getInventory()`, `getFoodData()`, `getAttributeValue(...)`, `getUUID()`,
  `getBotName()`, et ainsi de suite.
- L'API ignore les autorisations des commandes. Votre mod est responsable de décider qui peut l'appeler.
- Les robots persistent comme les joueurs normaux et sont sauvegardés lorsqu'ils se déconnectent.
- Un bot se déconnecte une seconde après sa mort, donc un bot mort peut disparaître entre les appels ; vérifier
  `bot.isRemoved()` ou `bot.isBotDead()` si vous conservez des références.
- `attack` et `use` utilisent la rotation et la position actuelles du bot. L'API n'ajoute rien
  visée automatique, recherche de chemin ou sélection de cible.
- Les modes répétitifs continuent jusqu'à ce qu'ils soient modifiés ou jusqu'à ce que le bot se déconnecte.

---

[Retour à la présentation de l'API](README.md) · [Retour à l'index de la documentation](../../README.md)
