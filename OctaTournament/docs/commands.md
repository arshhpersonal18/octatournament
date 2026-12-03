# OCTA TOURNAMENT — Simple Unified `/octa` Commands (`v2.1`)

All commands are unified under **`/octa`** (plus `/tc` for staff commentary).

## Participant + Admin Commands (`/octa <cmd>`)
| Command | Description |
|---------|-------------|
| `/octa help` | Show available commands |
| `/octa bracket` | Open Live Bracket & Matchup GUI |
| `/octa spectate [player\|exit]` | Spectate an active match or exit |
| `/octa practice <parkour\|duel\|accept\|leave>` | Warmup parkour or 1v1 duel |
| `/octa challenge <player>` | Informal 1v1 warmup challenge |
| `/octa vote <map>` | Vote for the next round's map |
| `/octa predict <player> [amount]` | Bet tokens on a round winner |
| `/octa tokens` | Check token balance |
| `/octa prizes` | View Robux + VIP prize breakdown |
| `/octa roblox <username>` | Set Roblox username for Robux prizes |
| `/octa stats [player]` | View player stats |
| `/octa cosmetics` | Toggle victory particles |

## Admin Commands (`/octa tournament <cmd>`)
| Command | Description |
|---------|-------------|
| `/octa tournament start` | Initialize lobby, NPC, arenas & open 50-player registration |
| `/octa tournament next` | Start Round 1 or advance to the next round |
| `/octa tournament round <list\|start\|set <n>\|skip\|stop>` | Control the 7-round configurable rotation |
| `/octa tournament pair [all]` | Pair 1v1s across 4 parallel PvP arenas (auto BYE) |
| `/octa tournament status` | View round, registration & match status |
| `/octa tournament stop` | Safely stop tournament & active rounds |
| `/octa tournament reset confirm` | Reset data & temporary arenas |
| `/octa tournament host <add\|remove> <player>` | Manage green Tournament Hosts |
| `/octa tournament player <info\|qualify\|eliminate> <player>` | Manage a player's tournament state |
| `/octa tournament match <list\|cancel [player]>` | View or cancel active matches |
| `/octa tournament map <list\|info\|tp> [map]` | Inspect or teleport to maps |
| `/octa tournament reward <status\|winners\|payout\|claim>` | Manage VIP & Robux rewards |
| `/octa tournament check` | Pre-flight check (NPC, GrimAC, AuthMe, Arenas) |
| `/octa tournament finish` | Broadcast final summary & save history |
| `/tc <message>` | Broadcast `[LIVE]` commentary to spectators |
