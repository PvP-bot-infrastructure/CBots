# Inventaire

## Barre de raccourcis

```text
/cbot slot <bot> <0-8>
```

Sélectionne un emplacement de barre de raccourcis. `0` est l'emplacement le plus à gauche, `8` le plus à droite, exactement comme les touches numériques
chez le client.

Les modificateurs d'attributs d'objet du bot (dégâts d'attaque, vitesse d'attaque, vitesse de déplacement, ...) sont mis à jour le
le prochain tick. Si vous en avez besoin immédiatement, utilisez le `applyEquipmentChanges` de l'API — voir
[docs/dev](../../dev/fr/README.md).

## Supprimer des éléments

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Supprime un élément de la pile sélectionnée ou de la pile entière avec `all`. Les éléments déposés se comportent comme
le joueur normal tombe et peut être récupéré.

## Donner des objets

Utilisez les commandes Vanilla normales. `/give` place les objets dans le premier emplacement d'inventaire libre :

```text
/give <bot> minecraft:diamond_sword
/give <bot> minecraft:bread 16
```

Pour placer un élément dans un emplacement spécifique, utilisez `/item replace` :

```text
/item replace entity <bot> hotbar.0 with minecraft:diamond_sword
/item replace entity <bot> hotbar.1 with minecraft:golden_apple 16
```

Emplacements d'équipement :

```text
/item replace entity <bot> weapon.mainhand with minecraft:mace
/item replace entity <bot> weapon.offhand with minecraft:shield
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
```

## Comportement de l'inventaire

- Les robots apparaissent avec un inventaire vide.
- Ils ont un inventaire normal de 36 emplacements et peuvent récupérer des objets.
- Les objets conservent leurs attributs, leur durabilité et leurs enchantements.
- Les inventaires sont sauvegardés lorsque le bot se déconnecte, comme un joueur normal.
- Les robots ont faim et peuvent manger avec [`/cbot use`](Combat.md#use-items).
