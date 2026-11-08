# Sélecteurs

Partout où `<bot>` est accepté, vous pouvez utiliser un nom de bot ou un sélecteur.

| Sélecteur | Signification |
| --- | --- |
| `@a` | Tous les robots de votre dimension actuelle |
| `@p` | Bot le plus proche de la source de commande |
| `@r` | Bot aléatoire dans votre dimension actuelle |
| `<name>` | Nom exact du bot, n’importe quelle dimension |

`@p` est mesuré à partir de la source de commande : un joueur, un bloc de commande ou la position de la console.
Un nom exact fonctionne dans toutes les dimensions, vous pouvez donc contrôler un robot dans le Nether depuis l'Overworld.

## Exemples

```text
/cbot attack @a constantly      # every bot in this dimension attacks
/cbot walk @a forward 40        # all bots walk forward for 2 seconds
/cbot info @p                   # state of the nearest bot
/cbot use @a stop               # stop using items on all bots
/cbot remove @r                 # remove one random bot
/cbot remove @a                 # remove all bots in this dimension
```

Si rien ne correspond, la commande signale `No bots matched ...`.

## Bon à savoir

- Les sélecteurs ne voient que les robots, pas les vrais joueurs.
- `@a` et `@r` sont limités à la dimension de la source de commande.
- Les robots d'autres dimensions sont accessibles par leur nom exact.
- La correspondance des sélecteurs n'est pas sensible à la casse.
