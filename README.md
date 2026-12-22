# The Hollow — Minecraft horror mod

Fabric mod for Minecraft 1.21.4 (Java 21).

## Gameplay
- A warning chest is placed at the world spawn.
- Its note tells the player to find shelter.
- After 30 seconds, The Hollow appears and searches for nearby players.
- It wanders, watches, and pursues a player it detects.
- When it catches a player, a non-graphic scare sequence starts and the player receives a Game Over screen.

## Build
Use Java 21 and run:

```bash
./gradlew build
```

The mod jar is produced in `build/libs/`.

## Install
Install Fabric Loader for Minecraft 1.21.4 and Fabric API, then place the built jar in the `mods` folder.
