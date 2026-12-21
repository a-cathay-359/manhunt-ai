# Manhunt AI (Minecraft Java 1.21.11 — Fabric)

Authentic survival Manhunt mod for Minecraft Java Edition 1.21.11 using Fabric.
Hunters run as server-side `ServerPlayerEntity` agents with real `PlayerInventory`
state, finite resources, empty-inventory survival progression (Wood -> Stone -> Iron -> Diamond),
team roles, PvP combat timing, inventory-only clutches, and behavioral adaptation.

## Requirements

- **Java Development Kit (JDK) 21** (required to build and run Minecraft 1.21.11)
- **Minecraft Java Edition 1.21.11**
- **Fabric Loader 0.18.1+**
- **Fabric API 0.141.0+1.21.11**
- **Gradle 8.10+** (installed locally, or run `gradle wrapper` first since binary `gradle-wrapper.jar` is omitted from text source archives)

## Build Instructions

1. Extract this archive into a folder (e.g. `manhunt-ai/`).
2. Confirm exact latest Yarn/Fabric API patch versions for 1.21.11 at <https://fabricmc.net/develop/> and update `gradle.properties` if needed.
3. Run:
   ```bash
   gradle build
   ```
   (If you generated the wrapper with `gradle wrapper`, run `./gradlew build` on macOS/Linux or `gradlew.bat build` on Windows.)
4. The compiled mod JAR is output to:
   ```
   build/libs/manhunt-ai-1.0.0.jar
   ```

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Copy `manhunt-ai-1.0.0.jar` and the matching `fabric-api` JAR into your `.minecraft/mods/` folder (and `server/mods/` for dedicated multiplayer servers).
3. Optional: copy `config/manhunt-ai.json` from this archive into `.minecraft/config/manhunt-ai.json` to keep your pre-configured settings.
4. Launch the game and enter `/manhunt` in chat (requires operator permission level 2 on multiplayer servers).

## Commands

- `/manhunt` — Open the interactive Manhunt GUI on the client
- `/manhunt start` — Spawn Hunters and start waiting for first move
- `/manhunt stop` — Stop the match and clean up all spawned AI entities
- `/manhunt status` — Display active state, goal progress, and alive Hunters
- `/manhunt difficulty <easy|normal|hard|expert|insane|custom_ai>`
- `/manhunt hunters <count>`
- `/manhunt mode <classic_manhunt|i_am_the_hunter>`
- `/manhunt reload` — Reload `config/manhunt-ai.json`

## Verification & Staged Scope Note

This source archive was authored against Minecraft 1.21.11 Fabric/Yarn conventions.
Because minor 1.21.x releases can tweak `ServerPlayerEntity`, `ServerPlayNetworkHandler`,
`CustomPayload`, and `EnderDragonFight` method descriptors, run `gradle compileJava`
locally with JDK 21 to verify mappings before distribution.

- **Core systems implemented in source:** Config persistence, Brigadier commands, 1.21 CustomPayload networking, client `ManhuntScreen` GUI, match lifecycle & goal detection, `ServerPlayerEntity` agent shell, PvP combat state machine (cooldowns, shield disable, W-tap/S-tap, crit hop, strafing), inventory-only clutch selector, survival progression state machine, mining scanner, team role coordinator, behavioral adaptation tracker, and AI Speedrunner controller.
- **Staged / requires in-game tuning:** Long-range 3D cave parkour (simplified local A* node budget), full Nether fortress & Ender Dragon end-crystal combat, and exact fake-player `PlayerListS2CPacket` skin/tab-list sync for dedicated servers.
