# OCTA TOURNAMENT — Complete Minecraft Tournament Server

**Event:** OCTA TOURNAMENT  
**Prize:** VIP RANK on `play.octadevs.fun`  
**Capacity:** 50 simultaneous participants  
**Platform:** Paper 1.21.1 (Java 21)

---

## 1. Architecture & Project Structure

```
OctaTournament/
├── pom.xml
├── README.md
└── src/main/
    ├── resources/
    │   ├── plugin.yml
    │   └── config.yml
    └── java/com/octadevs/tournament/
        ├── OctaTournamentPlugin.java
        ├── arenas/
        │   ├── ArenaManager.java
        │   ├── ChampionshipArenaBuilder.java
        │   ├── ParkourArenaBuilder.java
        │   ├── PvPArenaBuilder.java
        │   └── WaitingAreaBuilder.java
        ├── commands/
        │   ├── OctaCommand.java
        │   └── OctaTabCompleter.java
        ├── configuration/
        │   └── ConfigManager.java
        ├── holograms/
        │   └── TournamentHologramManager.java
        ├── kits/
        │   └── KitManager.java
        ├── listeners/
        │   ├── MatchListener.java
        │   ├── NpcListener.java
        │   ├── ParkourListener.java
        │   └── SecurityListener.java
        ├── matches/
        │   ├── Match.java
        │   ├── MatchManager.java
        │   └── MatchRecord.java
        ├── npc/
        │   └── TournamentNpcManager.java
        ├── phases/
        │   ├── Phase1ParkourManager.java
        │   └── Phase3ChampionshipManager.java
        ├── rewards/
        │   └── RewardManager.java
        ├── storage/
        │   └── SQLiteStorage.java
        ├── tournament/
        │   ├── PlayerState.java
        │   ├── TournamentManager.java
        │   ├── TournamentPhase.java
        │   └── TournamentPlayer.java
        └── utilities/
            ├── MessageUtil.java
            ├── ScoreboardUtil.java
            └── SoundUtil.java
```

---

## 2. Dependencies

* **Required:** Paper 1.21.1+ (Java 21)
* **Soft Dependencies (Installed):**
  * `DecentHolograms` (2.8.17) — NPC, Waiting Area, and Championship holograms
  * `LuckPerms` (5.5.71) + `VaultUnlocked` (2.20.3)
  * `ViaVersion` (5.12.3) + `ViaBackwards` (5.12.3) — Allows 1.21.11 and older clients to join
  * `AuthMe` (6.0.1-Spigot-1.21) — Offline/cracked authentication
  * `EssentialsX` + `EssentialsXChat` + `EssentialsXSpawn` (2.22.0)
  * `TAB` (6.2.1), `PlaceholderAPI` (2.12.3), `ProtocolLib` (5.4.0), `WorldEdit` (7.3.10), `WorldGuard` (7.0.12)

---

## 3. Permissions

* `octa.admin` (default: `op`) — Grants access to all `/octa tournament ...` admin commands and admin TAB completion.

---

## 4. Complete Command List

| Command | Description |
|---------|-------------|
| `/octa help` | Shows available commands |
| `/octa tournament start` | Initializes arenas, holograms, NPC, and opens 50-player registration |
| `/octa tournament status` | Displays phase, registration, qualified, eliminated, active matches & BYEs |
| `/octa tournament stop` | Safely stops tournament operations |
| `/octa tournament reset confirm` | Resets tournament data & removes temporary arenas |
| `/octa tournament phase-1 start` | Closes registration, teleports `PARTICIPANT`s to Parkour, starts Phase 1 |
| `/octa tournament phase-1 stop` | Ends Parkour, marks unfinished `PARTICIPANT`s `ELIMINATED`, removes arena |
| `/octa tournament phase-2 start` | Prepares 10x10 PvP arena & starts Phase 2 |
| `/octa tournament phase-2 stop` | Cancels active Phase 2 matches & removes PvP arena |
| `/octa tournament pair` | Randomly pairs 2 `PHASE_2` players (auto-assigns 1 random BYE if odd) |
| `/octa tournament matches` | Lists active matches |
| `/octa tournament match info` | Displays active match details |
| `/octa tournament match cancel [player]` | Cancels active match (all or for a specific player) |
| `/octa tournament phase-3 start` | Validates 2 `PHASE_3` finalists, builds 25x25 arena, starts Bo3 Final |
| `/octa tournament phase-3 stop` | Stops Grand Final & removes Championship arena |
| `/octa tournament final status` | Shows Bo3 score and current round |
| `/octa tournament final restart` | Resets Bo3 final score to 0-0 and restarts |
| `/octa tournament player <player>` | Shows UUID, state, BYE status, and match status |
| `/octa tournament eliminate <player>` | Manually eliminates a player |
| `/octa tournament qualify <player>` | Manually advances a player to the next state |
| `/octa tournament champion` | Displays crowned Champion & Runner-up |
| `/octa tournament reward status` | Shows manual VIP reward status (`PENDING` / `DELIVERED`) |
| `/octa tournament reward claim confirm` | Marks VIP reward as manually delivered |
| `/octa tournament finish` | Broadcasts final summary & saves permanent history |

---

## 5. Tournament Workflow

1. **Start & Register:** Run `/octa tournament start`. Players right-click the **OCTA TOURNAMENT** NPC in the lobby to register (max 50) and are teleported to the Waiting Area.
2. **Phase 1 (Parkour):** Run `/octa tournament phase-1 start`. Players complete the 7x7 parkour course and step on the gold finish plate to advance to `PHASE_2`. Run `/octa tournament phase-1 stop` when time is up.
3. **Phase 2 (1v1 Netherite PvP):** Run `/octa tournament phase-2 start`, then repeatedly run `/octa tournament pair` until 2 finalists have `PHASE_3` state. Odd counts automatically assign 1 random BYE (max 1 per player).
4. **Phase 3 (Grand Final Bo3):** Run `/octa tournament phase-3 start`. First finalist to 2 round wins becomes `CHAMPION`; the other becomes `RUNNER_UP`.
5. **Reward & Finish:** Grant VIP manually on `play.octadevs.fun`, then run `/octa tournament reward claim confirm` and `/octa tournament finish`.

---

## 6. v2 "Push All Limits" Expansion
- **6-Round Configurable Rotation (`rounds.yml`)**: `PARKOUR` -> `SPLEEF` -> `SURVIVAL_GAMES` -> `DUEL_BRACKET (Bo3)` -> `KING_OF_HILL` -> `END_WAR`
- **13 Gamemodes (`gamemodes/`)**: See [docs/gamemodes.md](docs/gamemodes.md)
- **13 Maps (`maps.yml`)**: See [docs/maps.md](docs/maps.md)
- **Robux Prize System (`prizes.yml`)**: `200 / 100 / 50 Robux` + CSV export (`payouts/*.csv`) + optional Discord webhook — see [docs/prizes.md](docs/prizes.md)
- **Commands & Spectator HUD**: `/tournament ...`, `/tc <msg>`, `%octa_*%` PlaceholderAPI expansion — see [docs/commands.md](docs/commands.md)
- **Optional Plugin Integrations**: See [docs/integrations.md](docs/integrations.md)
- **Testing**: See [TESTING.md](TESTING.md)

## 7. Troubleshooting

* **Holograms not showing:** Ensure `DecentHolograms-2.8.17.jar` is enabled in `/plugins`.
* **OP not working:** Check `enable-ops: true` in `plugins/LuckPerms/config.yml`.
* **SQLite database:** Stored at `plugins/OctaTournament/tournament.db` (portable across Linux/Windows).

