# Combate

## Ataque

`/cbot attack` es un verdadero clic izquierdo. El bot realiza el mismo raycast que un cliente desde su
dirección de mirada actual, aplica los mismos controles de ataque y cambios.

**No** apunta al enemigo más cercano, no gira ni se mueve. Apunta primero con `/cbot rotate`.

Los modos de ataque respetan el tiempo de reutilización del ataque básico: `constantly` espera la barra de fuerza de ataque
antes de hacer clic, por lo que el daño no se reduce al hacer clic como spam. `once` y `interval` hacen clic en el
hora solicitada.

## Maza aplastante

1. Dale al robot una maza: `/give <bot> minecraft:mace`
2. Seleccione su ranura: `/cbot slot <bot> 0`
3. Apunta al objetivo: `/cbot rotate <bot> <yaw> 90`
4. Asegúrate de que el objetivo esté frente al robot dentro del rango de ataque.
5. Ejecute `/cbot attack <bot> smash`.

El robot recibe la misma bonificación por caída que un golpe real desde cinco bloques. Sin maza, o sin
un objetivo dentro del alcance, el comando informa que el aplastamiento falló.

## Lanza

Las lanzas usan el flujo de arma perforante en lugar de un ataque normal.

- `/cbot attack <bot> once` realiza una puñalada.
- El daño cinético se inflige mientras el robot se mueve lo suficientemente rápido con una lanza.
- Habilite el sprint con `/cbot walk <bot> sprint true`, luego ejecute con
  `/cbot walk <bot> forward [ticks]`.
- Mantén presionado el clic derecho con `/cbot use <bot> constantly` para mantener activo el uso de la lanza mientras te mueves.
- El objetivo debe permanecer dentro del alcance de bloqueo de 2,0 a 4,5 de la lanza.

El daño cinético necesita una velocidad superior al umbral de la lanza, por lo que el robot debe estar corriendo.

## Usar elementos

`/cbot use` maneja comida, pociones, arcos, escudos, bloques y otros elementos que se pueden hacer clic derecho.

- El robot no puede atacar mientras come o bebe.
- `/cbot use <bot> stop` cancela el uso actual.
- `constantly` repite el uso cada 4 ticks, como mantener presionado el botón derecho en el cliente.

## Armadura y objetos retenidos

Dar equipo con comandos básicos:

```text
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
/item replace entity <bot> weapon.mainhand with minecraft:diamond_sword
/item replace entity <bot> weapon.offhand with minecraft:shield
```

Los artículos mantienen sus atributos, durabilidad y encantamientos normales.

## Daño

Los bots son jugadores de supervivencia normales. Sufren daños cuerpo a cuerpo, proyectiles, explosiones, incendios y caídas.
y pueden ser asesinados por mobs u otros jugadores. Un bot siempre se desconecta un segundo después de la muerte.
