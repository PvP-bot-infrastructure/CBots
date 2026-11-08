#FAQ

## Les joueurs doivent-ils installer un mod ?

Non. CBots est uniquement côté serveur. Les clients Vanilla peuvent rejoindre et voir les robots.

## Les robots apparaissent-ils dans la liste des onglets ?

Oui. Les robots sont de véritables entités `ServerPlayer`, ils apparaissent donc dans la liste des onglets et dans `/list`.

## Les robots comptent-ils dans la limite de joueurs ?

Oui. Les robots occupent les emplacements des joueurs, tout comme les vrais joueurs.

## Les robots sont-ils enregistrés ?

Oui. L'inventaire, la position, la santé et d'autres données d'un robot sont enregistrés lorsqu'il se déconnecte, de la même manière.
comme pour un joueur normal. Si un robot meurt, il se déconnecte après une seconde et ne réapparaît pas
par lui-même.

## Comment faire en sorte qu'un bot regarde quelque chose ?

Utilisez `/cbot rotate <bot> <yaw> [pitch]`. Le bot ne vise jamais automatiquement.

## Pourquoi `attack` ne fait-il rien ?

Raisons courantes :

- Aucune cible devant le bot ou hors de portée d'attaque.
- Le bot utilise un objet (manger, boire, bloquer).
- Le temps de recharge de l'attaque n'est pas prêt en mode `constantly`.
- Le robot ne tient pas d'arme pouvant attaquer.

Faites d'abord pivoter le robot, puis attaquez.

## Pourquoi le smash de masse échoue-t-il ?

Le smash nécessite une masse dans la main principale, une cible valide à portée et le réticule sur cette cible.
Sélectionnez l'emplacement de la masse et faites pivoter le robot, puis exécutez `/cbot attack <bot> smash`.

## Comment supprimer tous les robots ?

```text
/cbot remove @a
```

`@a` supprime tous les robots de votre dimension actuelle. Utilisez des noms exacts pour les robots dans d’autres dimensions.

## Puis-je utiliser `@a` dans d'autres commandes ?

Les sélecteurs de cette documentation appartiennent à `/cbot`. Les commandes Vanilla ont leurs propres sélecteurs
et peut également cibler les robots car les robots sont des joueurs.

## Les robots doivent-ils être OP ?

Non. Vous avez besoin d'OP (niveau d'autorisation 2) pour exécuter `/cbot`. Les robots n'exécutent pas de commandes.

## Pourquoi le robot a-t-il arrêté de marcher ?

La durée de `ticks` a expiré ou elle a été arrêtée avec `/cbot walk <bot> stop`.

## Pourquoi le bot ne bouge-t-il pas lorsqu'il attaque ?

Par conception. Les attaques utilisent uniquement la direction actuelle du regard. Marcher et attaquer sont indépendants, donc
vous pouvez commencer à marcher avec `/cbot walk` et attaquer en même temps.

## Quelle version de Minecraft est requise ?

Minecraft **26.3** avec Fabric Loader et Fabric API sur le serveur.

## Où se trouve la documentation de l'API ?

Les développeurs peuvent le trouver dans [docs/dev](../../dev/fr/README.md).
