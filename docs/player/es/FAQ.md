# Preguntas frecuentes

## ¿Los jugadores necesitan instalar un mod?

No. CBots solo está del lado del servidor. Los clientes de Vanilla pueden unirse y ver los bots.

## ¿Aparecen los bots en la lista de pestañas?

Sí. Los bots son entidades `ServerPlayer` reales, por lo que aparecen en la lista de pestañas y en `/list`.

## ¿Los bots cuentan para el límite de jugadores?

Sí. Los bots ocupan espacios para los jugadores, al igual que los jugadores reales.

## ¿Se salvan los bots?

Sí. El inventario, la posición, la salud y otros datos de un bot se guardan cuando se desconecta, lo mismo
forma como para un jugador normal. Si un bot muere, se desconecta después de un segundo y no reaparece.
por sí mismo.

## ¿Cómo hago para que un bot mire algo?

Utilice `/cbot rotate <bot> <yaw> [pitch]`. El robot nunca apunta automáticamente.

## ¿Por qué `attack` no hace nada?

Razones comunes:

- Ningún objetivo delante del robot o fuera del alcance de ataque.
- El robot está usando un elemento (comer, beber, bloquear).
- El tiempo de reutilización del ataque no está listo en el modo `constantly`.
- El robot no tiene un arma que pueda atacar.

Primero gira el robot y luego ataca.

## ¿Por qué falla el aplastamiento de la maza?

El smash necesita una maza en la mano principal, un objetivo válido dentro del alcance y la mira en ese objetivo.
Seleccione la ranura de la maza y gire el bot, luego ejecute `/cbot attack <bot> smash`.

## ¿Cómo elimino todos los bots?

```text
/cbot remove @a
```

`@a` elimina todos los bots en su dimensión actual. Utilice nombres exactos para bots en otras dimensiones.

## ¿Puedo usar `@a` en otros comandos?

Los selectores de esta documentación pertenecen a `/cbot`. Los comandos básicos tienen sus propios selectores.
y también puede apuntar a bots porque los bots son jugadores.

## ¿Los bots necesitan ser OP?

No. Necesitas OP (nivel de permiso 2) para ejecutar `/cbot`. Los bots no ejecutan comandos.

## ¿Por qué el robot dejó de caminar?

La duración de `ticks` expiró o se detuvo con `/cbot walk <bot> stop`.

## ¿Por qué el bot no se mueve cuando ataca?

A propósito. Los ataques sólo utilizan la dirección de mirada actual. Caminar y atacar son independientes, por lo que
puedes empezar a caminar con `/cbot walk` y atacar al mismo tiempo.

## ¿Qué versión de Minecraft se requiere?

Minecraft **26.3** con Fabric Loader y Fabric API en el servidor.

## ¿Dónde está la documentación de la API?

Los desarrolladores pueden encontrarlo en [docs/dev](../../dev/es/README.md).
