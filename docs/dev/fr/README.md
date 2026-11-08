# API CBots

API publique pour contrôler les faux joueurs CBots d'autres mods Fabric.

- Minecraft **26.3**, chargeur de tissu + API de tissu
- Point d'entrée : `ru.stepan1411.cbots.api.CbotApi` (méthodes statiques)
- Côté serveur uniquement : l'API manipule les entités `ServerPlayer`, elle doit donc s'exécuter sur le serveur

## Contenu

1. [Présentation et fil de discussion](README.md) — cette page
2. [Recherche et cycle de vie](lookup-and-lifecycle.md)
3. [Actions immédiates](actions.md)
4. [Mouvement et rotation](movement.md)
5. [Modes de répétition](modes.md)
6. [Inventaire et attributs](inventory-and-attributes.md)
7. [Exemples](examples.md)
8. [Remarques et limitations](notes.md)

---

## Threading et ticks

L'état de l'entité dans Minecraft appartient au thread du serveur. Appelez des méthodes API à partir d'un code déjà
s'y exécute : gestionnaires de commandes, événements de tick du serveur, gestionnaires de paquets ou votre propre code envoyé
retour au thread du serveur.

L'API **ne planifie jamais le travail pour un tick ultérieur**. Chaque méthode d'action fait son travail immédiatement
dans le fil appelant :

- `attack`, `use`, `smash`, `rotate`, `drop`, `swapHands`, `selectSlot`, `applyEquipmentChanges`
  et les assistants `...WithSlot` s'exécutent immédiatement.
- `jump` et `walk` enregistrent uniquement les entrées ; le mouvement réel est appliqué par le prochain mouvement du bot
  tick, exactement comme une clé détenue sur un vrai client.

Si vous êtes sur un autre thread, envoyez-le vous-même au serveur, par exemple avec
`server.execute(() -> CbotApi.attack(bot))`, et rappelez-vous que la tâche en file d'attente s'exécute ensuite pendant
traitement des tâches du serveur.

---

## Démarrage rapide

```java
import ru.stepan1411.cbots.api.CbotApi;
import ru.stepan1411.cbots.bot.CbotPlayer;

CbotPlayer bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
CbotApi.rotate(bot, 90.0F, 0.0F);
CbotApi.attack(bot);          // one left click, immediately
CbotApi.remove(bot);          // disconnect and forget the bot
```

---

Suivant : [Recherche et cycle de vie](lookup-and-lifecycle.md)
