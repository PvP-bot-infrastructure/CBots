# Inventario

## Barra de acceso rápido

```text
/cbot slot <bot> <0-8>
```

Selecciona una ranura de la barra de acceso rápido. `0` es la ranura más a la izquierda, `8` la más a la derecha, exactamente como las teclas numéricas
en el cliente.

Los modificadores de atributos de elementos del robot (daño de ataque, velocidad de ataque, velocidad de movimiento, ...) se actualizan el
el siguiente tic. Si los necesita de inmediato, utilice la API `applyEquipmentChanges`; consulte
[docs/desarrollador](../../dev/es/README.md).

## Dejar caer objetos

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Elimina un elemento de la pila seleccionada o toda la pila con `all`. Los elementos caídos se comportan como
El jugador normal cae y puede ser recogido.

## Dar artículos

Utilice comandos básicos normales. `/give` coloca artículos en el primer espacio libre del inventario:

```text
/give <bot> minecraft:diamond_sword
/give <bot> minecraft:bread 16
```

Para colocar un artículo en una ranura específica, use `/item replace`:

```text
/item replace entity <bot> hotbar.0 with minecraft:diamond_sword
/item replace entity <bot> hotbar.1 with minecraft:golden_apple 16
```

Espacios para equipos:

```text
/item replace entity <bot> weapon.mainhand with minecraft:mace
/item replace entity <bot> weapon.offhand with minecraft:shield
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
```

## Comportamiento del inventario

- Los bots aparecen con un inventario vacío.
- Tienen un inventario normal de 36 espacios y pueden recoger objetos.
- Los artículos mantienen atributos, durabilidad y encantamientos.
- Los inventarios se guardan cuando el bot se desconecta, como un jugador normal.
- Los bots tienen hambre y pueden comer con [`/cbot use`](Combat.md#use-items).
