# OCTA TOURNAMENT — Optional Integrations

All optional integrations are detected dynamically in `IntegrationManager` on startup. If a plugin JAR is missing, `OctaTournament` logs an informational message and uses its built-in module.

| Plugin | Purpose | Fallback when missing |
|--------|---------|-----------------------|
| `PlaceholderAPI` | Registers `%octa_round%`, `%octa_p1_health%`, `%octa_p2_health%`, `%octa_next_round%`, `%octa_tokens%`, `%octa_prize_pool%` | Skips expansion cleanly |
| `DecentHolograms` | NPC, Waiting Area, Championship, and Champion's Hall holograms | Logs warning, plugin runs normally |
| `PvPBracket` / `RadiantPvP` | External bracket provider | Built-in `DuelBracketMode` |
| `EventHorizon` | Random events in Survival Games | Built-in `SurvivalGamesMode` |
| `LuckyBlockBattle` | External lucky block drops | Built-in `LuckyBlocksMode` |
| `EndWar` | External Dragon Egg objective | Built-in `EndWarMode` |
