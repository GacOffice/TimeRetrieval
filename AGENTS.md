# AGENTS.md

## Tech Stack
- Mod ID: `time_retrieval`, root package: `com.gachipack.time_retrieval`.
- Target: NeoForge for Minecraft `1.21.1`.
- Entity animations: vanilla `HierarchicalModel` and `AnimationDefinition`.
- Constraints: no GeckoLib, no 1.21.2+ `EntityRenderState`, no new dependencies without explicit request.

## Working Rules
- Write all new code comments and player-facing messages in English.
- Do not modify `Config.java` or entity collision bounds (`EntityType.Builder.sized(...)`) without explicit instruction.
- Inspect existing code before referencing or guessing signatures.
- Do not invent facts, rules, or plans; mark anything unverified or absent in code as `TBD`.

## Build Command
- Standard check: `.\gradlew.bat spotlessApply compileJava` (do not pass `--no-daemon`).
- Run full `build` only when explicitly instructed.

## Context-Saving Rules
- Do not read `GrinchBossModel.java` or `GrinchBossModelAnimation.java` in full.
- `GrinchBossModelAnimation` contains exactly 6 `AnimationDefinition` constants: `idle`, `walk`, `simple_attack`, `slam`, `roar`, `throw_bomb`.
- Avoid bulk-reading textures, JSON resources, or `build/` outputs.

## Package Map & Entry Points
- `TimeRetrieval.java` — `@Mod` entry point, registers deferred registries, networking, commands, attributes, and server/player/chunk events.
- `Config.java` — common config spec (leave untouched unless requested).
- `block/` — `DoorControllerBlock`, `DoorPartBlock` (+ block entities), `TimeVaultBlock`, `GrinchAltarBlock`.
- `client/` — renderers (`GrinchBossRenderer`, `LoopNpcRenderer`, `DoorMultiblockRenderer`), models/animations, screens (`FirstLoopLoreScreen`, `LobbySettingsScreen`, `TimeVaultScreen`), `ClientModEvents`, `ClientPayloadHandler`.
- `command/` — `ModCommands`.
- `dungeon/` — `DungeonManager`, `DungeonSite`, `DungeonType`.
- `entity/` — `GrinchBossEntity`, `GiftBombProjectile`, `LoopNpcEntity`, `NpcRole`.
- `item/` — `DungeonCompassItem`, `GrinchLureItem`, `StolenOrnamentItem`.
- `menu/` — `TimeVaultMenu`.
- `network/` — `ModNetwork` and payload classes (`FirstLoopLore`, `LobbyAction`, `OpenSettings`, `OpenVault`, `UpdateSettings`).
- `registry/` — `ModBlocks`, `ModBlockEntities`, `ModItems`, `ModEntities`, `ModMenus`, `ModCreativeTabs`.
- `sync/` — `SharedStateManager`, `AtomicJsonStore`, `GameState`, `LobbyState`, `LoopLimits`, `ServerRole`, `VaultScope`.
- `timeloop/` — `TimeLoopController`, `TimeLoopBridge`, `TimeLoopWorldData`, `LoopPhase`, `TransferHelper`.
- `world/` — `ChristmasTreePlacer`.
- `archive/` — legacy `TimeZone` / `TimeLoopEntry` / `TimeLoopSavedData` classes.

## Documentation Maintenance
- After significant code changes, update only the affected lines in `docs/progress.md`, `docs/bugs.md`, and (for behavior changes) `docs/specs.md`.
