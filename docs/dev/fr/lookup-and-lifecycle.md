# Recherche et cycle de vie

[Retour à la présentation de l'API](README.md)

## Recherche

```java
public static Collection<CbotPlayer> getBots()
public static CbotPlayer getBot(String name)
public static List<CbotPlayer> resolve(String selector, ServerLevel level, Vec3 sourcePosition)
```

| Méthode | Descriptif |
| --- | --- |
| `getBots()` | Instantané immuable de tous les robots en direct. |
| `getBot(name)` | Bot par nom (insensible à la casse), ou `null` s'il n'existe pas. |
| `resolve(...)` | Résout un nom de bot ou l'un des sélecteurs ci-dessous. Renvoie une liste vide lorsque rien ne correspond. |

Sélecteurs :

| Sélecteur | Signification |
| --- | --- |
| `@a` | Tous les robots du niveau donné. |
| `@p` | Bot le plus proche de `sourcePosition` dans le niveau donné. |
| `@r` | Bot aléatoire dans le niveau donné. |
| `<name>` | Nom exact du robot ; fonctionne à travers les dimensions. |

La recherche ne se lance pas lorsque rien ne correspond — `getBot` renvoie `null` et `resolve` renvoie un
liste vide.

---

## Apparition

```java
public static CbotPlayer spawn(ServerLevel level, Vec3 position,
                               float yaw, float pitch, String name)
public static CbotPlayer spawn(ServerLevel level, double x, double y, double z,
                               float yaw, float pitch, String name)
```

- Les noms doivent correspondre à `[A-Za-z0-9_]{1,16}` et être uniques parmi les joueurs et les robots.
- `spawn` lance `IllegalArgumentException` pour un nom invalide et `IllegalStateException` lorsque
  le nom est déjà pris.
- Les robots générés sont des joueurs de survie avec une santé complète, de la nourriture et un inventaire vide.

---

## Suppression

```java
public static void remove(CbotPlayer bot)
public static boolean remove(String name)
```

- `remove(bot)` déconnecte le bot et le supprime de la liste des robots.
- `remove(name)` renvoie `false` si aucun bot portant ce nom n'existe.

Les robots se déconnectent également d'eux-mêmes une seconde après la mort, comme un client fermant le jeu.

---

Suivant : [Actions immédiates](actions.md)
