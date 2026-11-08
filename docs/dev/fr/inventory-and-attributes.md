# Inventaire et attributs

[Retour à la présentation de l'API](README.md)

```java
public static void selectSlot(CbotPlayer bot, int slot)
public static void swapHands(CbotPlayer bot)
public static void applyEquipmentChanges(CbotPlayer bot)
public static void attackWithSlot(CbotPlayer bot, int slot)
public static void useWithSlot(CbotPlayer bot, int slot)
```

| Méthode | Descriptif |
| --- | --- |
| `selectSlot(bot, slot)` | Sélectionne l'emplacement de la barre de raccourcis `0-8`. Modifie uniquement la sélection ; Les modificateurs d'attributs d'élément sont mis à jour au prochain tick, comme une vraie touche de barre de raccourci. |
| `swapHands(bot)` | Échange la main principale et la main secondaire exactement comme l'action vanille `SWAP_ITEM_WITH_OFFHAND`, puis actualise immédiatement les attributs. |
| `applyEquipmentChanges(bot)` | Force désormais la détection de l'équipement vanille : modificateurs d'attributs d'objet, effets de localisation d'enchantement et paquet d'équipement. |
| `attackWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `attack`, le tout en un seul appel. |
| `useWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `use`, le tout en un seul appel. |

---

## Échange d'attributs

Vanilla applique une fois les modificateurs d'attributs d'objet (dégâts d'attaque, vitesse d'attaque, vitesse de déplacement, ...)
par tick. Cela signifie qu'un échange de barre de raccourci suivi d'une attaque dans le même tick utiliserait toujours l'ancien
les statistiques de l'arme.

`applyEquipmentChanges` appelle immédiatement la même détection d'équipement standard, donc le nouveau
des modificateurs sont en place avant la prochaine action :

```java
CbotPlayer bot = CbotApi.getBot("TestBot");

// Slot 0: stick, slot 1: diamond sword
CbotApi.attackWithSlot(bot, 1);   // switches to the sword, applies its modifiers, then attacks
```

Utilisez les pièces séparément lorsque vous avez besoin de plus de contrôle :

```java
CbotApi.selectSlot(bot, 1);
CbotApi.applyEquipmentChanges(bot);
// attributes are up to date here
CbotApi.attack(bot);
```

`swapHands` inclut déjà l'actualisation de l'attribut car l'action d'échange manuel vanille est
normalement suivi d'une coche.

---

Suivant : [Exemples](examples.md)
