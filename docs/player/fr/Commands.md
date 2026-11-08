# Commandes

Toutes les commandes commencent par `/cbot` et nécessitent le niveau d'autorisation 2 (gamemasters / OP).

Partout où `<bot>` est accepté, vous pouvez utiliser un nom de bot ou un sélecteur — voir [Sélecteurs](Selectors.md).

| Commande | Ce qu'il fait |
| --- | --- |
| `/cbot spawn <name>` | Générer un bot |
| `/cbot remove <bot>` | Supprimer un ou plusieurs robots |
| `/cbot attack <bot> ...` | Clic gauche |
| `/cbot use <bot> ...` | Clic droit |
| `/cbot walk <bot> ...` | Marcher, s'arrêter ou basculer en sprint |
| `/cbot jump <bot>` | Sauter |
| `/cbot rotate <bot> <yaw> [pitch]` | Définir la direction du regard |
| `/cbot slot <bot> <0-8>` | Sélectionnez un emplacement de barre de raccourcis |
| `/cbot drop <bot> [all]` | Déposer un article |
| `/cbot info <bot>` | Imprimer l'état du bot |

## Apparition

```text
/cbot spawn <name>
```

Crée un bot à votre position et rotation. Les noms doivent comporter de 1 à 16 caractères : lettres, chiffres ou
souligné et ne doit pas être utilisé par un autre joueur ou un autre robot.

Les robots apparaissent en tant que joueurs de survie en pleine santé, en pleine faim et avec un inventaire vide.

## Supprimer

```text
/cbot remove <bot>
```

Déconnecte le bot, diffuse "quitté le jeu" et le supprime de la liste des robots et de la liste des onglets.
Les robots se déconnectent également d'eux-mêmes une seconde après leur mort.

## Attaque

```text
/cbot attack <bot> once
/cbot attack <bot> interval [seconds]
/cbot attack <bot> constantly
/cbot attack <bot> smash
/cbot attack <bot> stop
```

- `once` — un clic gauche sur le tick suivant.
- `interval [seconds]` — un clic tous les `seconds` (par défaut `1`).
- `constantly` — clique sur le temps de recharge de l'attaque vanille lorsqu'une cible est devant.
- `smash` — effectue immédiatement un smash de masse.
- `stop` — arrête d'attaquer.

Le robot ne se retourne jamais et ne marche jamais tout seul. Visez-le d'abord avec `/cbot rotate`.

## Utilisation

```text
/cbot use <bot> once
/cbot use <bot> interval [seconds]
/cbot use <bot> constantly
/cbot use <bot> stop
```

Clic droit : manger, boire, tirer, bloquer avec un bouclier, placer un bloc et ainsi de suite. Pendant que le bot est
en utilisant un objet qu'il n'attaque pas. `stop` annule également l'utilisation en cours.

## Marcher

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
```

Commence ou arrête de marcher. `ticks` est la durée en ticks de jeu (20 ticks = 1 seconde) ; sans ça
le bot marche jusqu'à `stop`. `sprint` bascule le sprint pour une marche ultérieure.

Les directions sont relatives à la direction du regard du robot.

## Sauter

```text
/cbot jump <bot>
```

Fait sauter le robot. Utile pour gravir des marches d’un pâté de maisons ou pour esquiver.

## Rotation

```text
/cbot rotate <bot> <yaw> [pitch]
```

Définit la direction dans laquelle regarde le bot.

- `yaw` est horizontal, de `-180` à `180`. `0` = sud, `90` = ouest, `180` = nord,
  `-90` = est.
- `pitch` est vertical, de `-90` (haut) à `90` (bas). Sans cela, le pitch actuel est conservé.

## Emplacement

```text
/cbot slot <bot> <0-8>
```

Sélectionne un emplacement de barre de raccourcis. Les modificateurs d'attributs d'objet (dégâts d'attaque, vitesse d'attaque, ...) sont mis à jour sur le
cochez ensuite, tout comme appuyer sur une touche de barre de raccourci dans le client.

## Supprimer

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Supprime un élément de la pile sélectionnée ou de la pile entière avec `all`.

## Informations

```text
/cbot info <bot>
```

Imprime l'état du bot : utilisation de l'objet, sprint, vitesse, mouvement, état fondamental et distance de chute.
Utile pour vérifier le comportement de la lance et de la masse.
