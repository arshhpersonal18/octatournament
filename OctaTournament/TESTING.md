# OCTA TOURNAMENT — Testing Guide

## 1. Automated Unit Tests (`TournamentV2Test.java`)
Verified:
- `GameModeRegistry`: All 13 gamemodes register and resolve case-insensitively.
- `Robux Prize Computation`: Top-3 sorting maps 1st -> 200, 2nd -> 100, 3rd -> 50 Robux.

## 2. Manual In-Game Verification Script
1. Start Paper `1.21.1` and run `/octa check`.
2. Run `/tournament prizes` → verify `200 / 100 / 50 Robux` displays from `prizes.yml`.
3. Run `/tournament roblox TestRBLX` and `/tournament tokens`.
4. Run `/tournament map list` → verify all 13 maps load.
5. Run `/tournament rounds list` → verify 6 rounds load (`PARKOUR`, `SPLEEF`, `SURVIVAL_GAMES`, `DUEL_BRACKET`, `KING_OF_HILL`, `END_WAR`).
6. Run `/tournament start` → verify voting opens (`30s`) and rounds advance via `/tournament rounds skip`.
7. After Round 6 finishes, check `plugins/OctaTournament/payouts/pending_*.csv` and run `/tournament payout <player> 1 PAID`.
