# Known Bugs & Technical Debt

- `DungeonType.fromId(String)` does not trim surrounding whitespace (e.g. `"  belfry_sanctum  "` falls back to `FROST_CITADEL`), unlike `VaultScope.fromName(String)` (caught by `DungeonTypeTest.fromIdTrimsSurroundingWhitespace`).
