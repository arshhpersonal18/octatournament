# OCTA TOURNAMENT — Gamemodes (`v2`)

All gamemodes implement `com.octadevs.tournament.gamemodes.GameMode` (`id()`, `start(arena, participants)`, `stop()`, `getScores()`, `isFinished()`) and are registered in `GameModeRegistry`.

| ID | Description | Win Condition |
|----|-------------|---------------|
| `PARKOUR` | Timed parkour course with gold finish plate | Fastest finish / placement points |
| `SPLEEF` | Efficiency V shovel + snowballs, multi-layer snow | Last standing |
| `TNT_RUN` | Sand over TNT decays under feet | Last alive |
| `SUMO` | Knockback II stick on elevated platform | Last on platform |
| `SURVIVAL_GAMES` | Loot chests + shrinking WorldBorder | Last alive + kill points |
| `BATTLE_ROYALE` | SG + periodic Supply Drops with fireworks | Last alive |
| `DUEL_BRACKET` | Automated 1v1 bracket (`best_of: N`) | Bracket winner |
| `KING_OF_HILL` | Capture & hold the Gold Zone | Highest points at timer |
| `BUILD_BATTLE` | Creative build theme + Nether Star voting | Most votes |
| `QUIZ` | Timed Minecraft trivia in chat | Most correct answers |
| `LUCKY_BLOCKS` | Break Sponge blocks for random gear/traps | Last alive |
| `END_WAR` | Capture & hold the Dragon Egg | Highest objective points |
| `BLOCK_PARTY` | Stand on announced concrete color before drop | Last standing |

## How to Add a New Gamemode
1. Create a class in `com.octadevs.tournament.gamemodes` extending `AbstractArenaGameMode` (or implementing `GameMode`).
2. Register it inside `OctaTournamentPlugin#registerAllGameModes()`.
3. Reference its `id()` in `rounds.yml` and `maps.yml`.
