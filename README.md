# MeliUtils

Mod de utilidades para Minecraft **1.20.1 · Forge 47.4.10** (Java 17).

Requiere el mod [MeliCore](../MeliCore) **en el servidor**. Sin MeliCore, MeliUtils queda desactivado.

## Instalacion
| Mod | Servidor | Clientes |
|---|---|---|
| MeliUtils | si | **si (obligatorio para entrar)** |
| MeliCore | si | no |

## Comandos (OP nivel 2)
- `/ragelock on|off <@a | @s | nick>` bloquea o desbloquea Escape, Alt+F4 y el cierre de ventana. Se mantiene aunque se desconecten.
- `/ragelock list` muestra quien esta bloqueado.
- `/meliutils scan <@a | @s | nick>` repite la verificacion anti-cliente no permitido.
- `/meliutils mods <nick>` muestra en el chat los mods del jugador (nombre del jar -> ids).

## Verificacion anti-cliente (scan)
Al entrar, el servidor pide al cliente una revision. Se buscan palabras bloqueadas en mods cargados, archivos de `mods/`,
argumentos de Java, classpath e hilos. Si encuentra algo o no responde a tiempo, expulsa y avisa a los OPs.
Configuracion en el servidor: `config/meliutils-common.toml` (`blockedKeywords`, `timeoutSeconds`, `enabled`).
Es de mejor esfuerzo: un cliente modificado puede ocultarse.

## Compilar
Con Java 17 y Gradle 8.x:

    gradle build

El jar queda en `build/libs/`. En GitHub se compila solo con cada push (pestana **Actions** -> descargar el artefacto).
