# Progress

## Completed
- Repository setup, MIT license, and CI release workflow (`6064cd2`, `f443b44`, `26f49a8`, `66df9a3`).
- Legacy `TimeZone` / `TimeLoopEntry` archive hierarchy (`b3c5c6d`).
- Time-loop starter, float minutes, loop limits, and first-run boss bar (`55a04bc`, `524de9e`, `47a104a`, `2beca44`).
- Core `v0.1` systems present in code (`0bdd72b`, `0e18a23`):
  - `ModBlocks`, `ModBlockEntities`, `ModItems`, `ModEntities`, `ModMenus`, `ModCreativeTabs`.
  - `TimeLoopController`, `SharedStateManager`, multiblock door, NPC roles, and client screens/network payloads.
  - 5-dungeon placement & generation system (`DungeonManager`, `DungeonType`).
  - `GrinchBossEntity` (scaling, 2 phases, 4 attack types, minions, rewards), `GiftBombProjectile`, `GrinchLureItem`, and `GrinchAltarBlock`.
  - Recent fix for cinder dungeon (`0e18a23`).
- Closed all 5 open items from `docs/bugs.md`: removed unused `grinch_old.png`, switched `GrinchAltarBlock` to level-wide `isGrinchNearby(serverLevel)` (and removed the unused 3-arg overload), made `GRINCH_VICTORY_KEY` fire-resistant, gated `discardLinkedMinions` on `reason.shouldDestroy()`, and localized the `GrinchLureItem` no-safe-spot message.
- Enabled `neoForge.unitTest` in `build.gradle`, removed `SharedStateManagerTest`, added `DungeonSiteTest`, strengthened edge-case tests, and ran `.\gradlew.bat spotlessApply test` (33 tests, 32 passed, 1 failed: `DungeonTypeTest.fromIdTrimsSurroundingWhitespace`).

## Open Tasks
- No `TODO`/`FIXME` comments exist in Java sources.
- Further `v0.1` roadmap items: `TBD`.
