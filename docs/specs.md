# Specs (Current Implementation Snapshot)

## Core Loop & Lobby
- `ServerRole`: `LOBBY`, `GAME`, `SINGLE_SERVER`.
- `LoopPhase`: `IDLE`, `RUNNING`, `SHIFT_BEFORE_SAVE`, `FINAL_SPRINT`, `VICTORY`, `GAME_OVER_WAIT`, `TRANSFERRING_SHUTDOWN`.
- On `ServerStarted`, `TimeLoopController` initializes `SharedStateManager`, resets transient shutdown/game-over state on `GAME`, ensures dungeon targets, and auto-places the 5x1x6 starting multiblock door plus a `RETURN_TO_LOBBY` NPC near spawn (when `AUTO_PLACE_DOOR_ON_START` is enabled).
- On first player login to a `GAME`/`SINGLE_SERVER` world while `IDLE`, the loop auto-starts using `LobbyState` settings, attaches the `ServerBossEvent` timer bar, and grants `DUNGEON_COMPASS` if missing (also on respawn).
- `NpcRole`: `RETURN_TO_LOBBY`, `RESTART_VOTE`, `LOBBY_SETTINGS`, `START_GAME`.
- Exact vote, transfer, vault, and lore screen mechanics: `TBD` (not inspected in detail).

## Dungeons (`DungeonManager`, `DungeonType`)
- 5 sites placed 190–440 blocks from overworld spawn in sectors, avoiding ocean, deep ocean, and river biomes.
- Structures generate on `ChunkEvent.Load` or when a player comes within 96 blocks; marked visited within 22 blocks.
- Key dungeons: `frost_citadel` (`frost_key`), `belfry_sanctum` (`bell_key`), `starlight_observatory` (`star_key`).
- Summon dungeons: `cinder_hearth_crypt` (`grinch_lure`), `tainted_workshop` (`grinch_altar`).
- Internal structure templates and loot table JSON contents: `TBD`.

## `GrinchBossEntity`
- Base attributes: 140 HP, 0.30 speed, 8 attack damage, 4 armor, 0.55 knockback resistance, 40 follow range; persistent (`setPersistenceRequired`, never despawns by distance), freeze-immune.
- Scaling: +80 max HP per additional alive survival/adventure player within 48 blocks on first tick.
- Boss bar: red `NOTCHED_10` `ServerBossEvent`.
- Summoning:
  - `GrinchLureItem`: checks `GrinchBossEntity.isGrinchNearby(serverLevel)`, searches safe ground near the player avoiding lava/fire/magma, consumes 1 item (outside creative).
  - `GrinchAltarBlock`: accepts 1 `stolen_ornament` or 4 emeralds, checks `isGrinchNearby(serverLevel)`, consumes input (outside creative).
- Attacks:
  - `SIMPLE_ATTACK`: front AoE (base damage, +2 in phase 2) with knockback; hit at tick 23, end at 40.
  - `SLAM`: AoE + knockback + Slowness II (60t), 6 dmg (8 in phase 2); hit at tick 40, end at 60.
  - `LEAP_SLAM`: leaps toward target at tick 35, slams at tick 40, end at 60.
  - `THROW_BOMB`: launches arcing `GiftBombProjectile` at tick 25, end at 45.
- Phase 2: triggers once at <=50% HP (`ROAR`), shortens pending/subsequent cooldowns, increases damage, and spawns 2 baby `Zombie` minions (14 HP, dyed red/green leather armor, 0 drop chance, tagged `GrinchBossOwner`, discarded when the boss dies or is removed).
- Death rewards: 150 XP, 6–10 emeralds, 1–2 golden apples, and `GRINCH_VICTORY_KEY` given directly to the killer/nearest player within 48 blocks (or dropped invulnerable with unlimited lifetime).

## `GiftBombProjectile`
- Extends `ThrowableItemProjectile` (default item: `Items.TNT`).
- Rests without gravity on impact with a 25-tick fuse (`DATA_PRIMED`), or explodes after 160 flight ticks.
- Explosion: 2.5 radius, up to 8 damage + knockback, no block destruction; ignores owner and `GrinchBossEntity`.

## Registries
- Blocks (`ModBlocks`): `door_controller`, `door_part`, `time_vault`, `grinch_altar`.
- Block entities (`ModBlockEntities`): `door_controller`, `door_part`.
- Items (`ModItems`): `time_vault`, `door_controller`, `grinch_altar`, `frost_key`, `bell_key`, `star_key`, `grinch_victory_key`, `dungeon_compass`, `grinch_lure`, `stolen_ornament`.
- Entities (`ModEntities`): `loop_npc` (0.6×1.95), `grinch_boss` (0.85×2.3), `gift_bomb` (0.35×0.35).
- Menus (`ModMenus`) and creative tabs (`ModCreativeTabs`): `TBD`.
