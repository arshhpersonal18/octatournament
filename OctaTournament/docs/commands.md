# OCTA TOURNAMENT — Unified `/octa` Commands (`v2.1`)

All tournament functionality is unified under **one main command: `/octa`** (plus `/tc` for staff commentary).

## Player Commands
| Command | Permission | Description |
|---------|------------|-------------|
| `/octa help` | `default` | Show available commands |
| `/octa bracket` / `/octa watch` | `octatournament.spectate` | Open Live Bracket & Matchup GUI |
| `/octa spectate [player\|exit]` | `octatournament.spectate` | Spectate active match or leave |
| `/octa practice <parkour\|duel\|accept\|leave>` | `default` | Warmup parkour or 1v1 duel |
| `/octa challenge <player>` | `octatournament.challenge` | Informal 1v1 warmup challenge |
| `/octa predict <player> [amount]` | `octatournament.predict` | Bet tokens on a round winner |
| `/octa arena vote <map>` | `octatournament.vote` | Vote for the next round's map |
| `/octa tokens` | `default` | Check token balance |
| `/octa prizes` | `octatournament.prizes` | View Robux prize breakdown |
| `/octa roblox <username>` | `default` | Set Roblox username for Robux prizes |
| `/octa stats [player]` | `default` | View player combat & token stats |
| `/octa cosmetics` | `default` | Toggle victory particles |

## Admin Commands (`octa.admin` / `octatournament.admin`)
| Command | Description |
|---------|-------------|
| `/octa check` | Pre-flight check (NPC, GrimAC, AuthMe, Sonar, Arenas) |
| `/octa tournament start\|status\|stop\|reset confirm` | Lifecycle & registration |
| `/octa tournament rounds list\|start\|skip\|next\|set <n>` | 6-round configurable rotation |
| `/octa tournament map list\|info <map>\|tp <map>` | Inspect or teleport to maps |
| `/octa tournament host add\|remove <player>` | Manage green Tournament Hosts |
| `/octa tournament phase-1\|phase-2\|phase-3 <start\|stop>` | Classic 3-phase tournament flow |
| `/octa tournament pair [all]` | Pair 1v1s across 4 parallel arenas (auto BYE) |
| `/octa tournament matches\|match info\|cancel [player]` | Active match management |
| `/octa tournament player <p>\|eliminate <p>\|qualify <p>` | Manual player state control |
| `/octa tournament winners` | View Top-3 Robux winners & payout status |
| `/octa tournament payout <player> <1\|2\|3> <PAID\|PENDING>` | Update CSV & `payouts.log` |
| `/octa tournament champion\|reward <status\|claim>\|finish` | VIP reward tracking & summary |
| `/tc <message>` | Broadcast `[LIVE]` commentary to spectators |
