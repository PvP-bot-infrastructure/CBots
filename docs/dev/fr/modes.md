# Modes de répétition

[Retour à la présentation de l'API](README.md)

Pour un comportement continu, définissez un mode ; le bot le répète à partir de son propre tick.

```java
public static void setAttackMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
public static void setUseMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
```

`ActionMode` valeurs :

| Mode | Comportement |
| --- | --- |
| `ONCE` | Effectue l'action au tick suivant, puis revient à `STOP`. |
| `INTERVAL` | Se répète toutes les `intervalSeconds` secondes (arrondi à au moins 1 tick). |
| `CONSTANTLY` | Se répète aussi vite que la vanille le permet (temps de recharge de l'attaque / délai de clic droit de 4 ticks). |
| `STOP` | Arrête le mode. Pour `use`, arrête également l'utilisation actuelle de l'élément. |

L'argument `intervalSeconds` est ignoré sauf si le mode est `INTERVAL`. Ces modes sont les seuls
Opérations API intentionnellement pilotées par des ticks ; utilisez `attack` / `use` lorsque vous avez besoin d'un seul
clic immédiat.

---

Suivant : [Inventaire et attributs](inventory-and-attributes.md)
