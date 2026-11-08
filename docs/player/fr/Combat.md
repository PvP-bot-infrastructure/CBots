# Combattre

## Attaque

`/cbot attack` est un vrai clic gauche. Le bot effectue le même raycast qu'un client depuis son
direction actuelle du regard, applique les mêmes tests d'attaque et les mêmes mouvements.

Il ne vise **pas** l'ennemi le plus proche, ne tourne pas ou ne bouge pas. Visez-le d'abord avec `/cbot rotate`.

Les modes d'attaque respectent le temps de recharge de l'attaque vanille : `constantly` attend la barre de force d'attaque
avant de cliquer, afin que les dégâts ne soient pas réduits par les clics spam. `once` et `interval` cliquent en
heure demandée.

## Fracas de masse

1. Donnez une masse au robot : `/give <bot> minecraft:mace`
2. Sélectionnez son emplacement : `/cbot slot <bot> 0`
3. Visez la cible : `/cbot rotate <bot> <yaw> 90`
4. Assurez-vous que la cible est devant le bot à portée d'attaque.
5. Exécutez `/cbot attack <bot> smash`.

Le bot reçoit le même bonus de chute qu'un véritable smash de cinq blocs. Sans masse, ou sans
une cible à portée, le commandement signale que le smash a échoué.

## Lance

Les lances utilisent le flux de l'arme perçante au lieu d'une attaque normale.

- `/cbot attack <bot> once` effectue un coup de couteau.
- Des dégâts cinétiques sont infligés pendant que le robot se déplace assez vite avec une lance.
- Activez le sprint avec `/cbot walk <bot> sprint true`, puis courez avec
  `/cbot walk <bot> forward [ticks]`.
- Maintenez le clic droit avec `/cbot use <bot> constantly` pour garder l'utilisation de la lance active pendant le déplacement.
- La cible doit rester dans la portée de blocage de la lance de 2,0 à 4,5.

Les dégâts cinétiques nécessitent une vitesse supérieure au seuil de la lance, le robot doit donc sprinter.

## Utiliser des objets

`/cbot use` gère la nourriture, les potions, les arcs, les boucliers, les blocs et autres objets contextuels.

- Le robot ne peut pas attaquer en mangeant ou en buvant.
- `/cbot use <bot> stop` annule l'utilisation en cours.
- `constantly` répète l'utilisation tous les 4 ticks, comme si vous mainteniez un clic droit dans le client.

## Armure et objets détenus

Donnez de l'équipement avec les commandes vanilla :

```text
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
/item replace entity <bot> weapon.mainhand with minecraft:diamond_sword
/item replace entity <bot> weapon.offhand with minecraft:shield
```

Les objets conservent leurs attributs normaux, leur durabilité et leurs enchantements.

## Dégâts

Les robots sont des joueurs de survie normaux. Ils subissent des dégâts de mêlée, de projectile, d'explosion, de feu et de chute,
et ils peuvent être tués par des foules ou d'autres joueurs. Un bot se déconnecte toujours une seconde après sa mort.
