# The Hollow — Minecraft horror mod

Fabric mod for Minecraft 1.21.4 (Java 21).

## Gameplay
- When the first player enters the Overworld, a chest appears nearby.
- The chest contains an item named "Блокнот".
- The player has 30 seconds to find a hiding place.
- After 30 seconds, The Hollow (currently represented by a Husk) appears nearby and targets players to search for them.
- When it reaches a player, a short non-graphic scare effect is triggered.

## Build
Use Java 21 and run:

```bash
./gradlew build
```

The mod jar is produced in `build/libs/`.

## Install
Install Fabric Loader for Minecraft 1.21.4 and Fabric API, then place the built jar in the `mods` folder.
