# Mouvement

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
/cbot jump <bot>
/cbot rotate <bot> <yaw> [pitch]
```

## Marcher

`walk` commence à déplacer le robot dans l'une des quatre directions par rapport à l'endroit où il regarde.

- `ticks` est la durée en ticks de jeu. 20 ticks = 1 seconde.
- Sans `ticks` le bot marche jusqu'à `/cbot walk <bot> stop`.
- Démarrer une nouvelle direction remplace celle actuelle.
- La marche ne change pas la direction du regard.

## Sprint

```text
/cbot walk <bot> sprint true
/cbot walk <bot> sprint false
```

Le sprint affecte la marche ultérieure. `true`/`on` l'active, `false`/`off` le désactive. Le sprint est
requis pour les dégâts cinétiques de la lance.

## Sauter

```text
/cbot jump <bot>
```

Fait sauter le robot. Un saut n’arrête pas la marche, il peut donc être utilisé pour monter des marches tout en se déplaçant.

## Rotation

```text
/cbot rotate <bot> <yaw> [pitch]
```

- `yaw` — direction horizontale de `-180` à `180` : `0` = sud, `90` = ouest, `180` = nord,
  `-90` = est.
- `pitch` — direction verticale de `-90` (haut) à `90` (bas). Sans cela, le pitch actuel est conservé.

La rotation est appliquée immédiatement et est utilisée par les attaques et l'utilisation d'objets. Le bot ne vise jamais son
propre.

## Exemple

Avancez pendant deux secondes en sprintant, puis sautez :

```text
/cbot walk Explorer sprint true
/cbot walk Explorer forward 40
/cbot jump Explorer
```

Arrêtez tous les robots dans la dimension :

```text
/cbot walk @a stop
```
