# OCTA TOURNAMENT — Commands & Permissions

## `/tournament` Commands (v2)
| Command | Permission | Description |
|---------|------------|-------------|
| `/tournament start` | `octatournament.admin` | Start the configurable 6-round rotation |
| `/tournament rounds list\|skip\|next\|set <n>` | `octatournament.admin` | Manage round progression |
| `/tournament map list\|info <map>\|tp <map>` | `octatournament.admin` | Inspect or teleport to maps |
| `/tournament predict <player> [amount]` | `octatournament.predict` | Bet tokens on a winner |
| `/tournament arena vote <map>` | `octatournament.vote` | Vote for next round's map |
| `/tournament spectate <player\|exit>` | `octatournament.spectate` | Spectate active matches |
| `/tournament watch` / `/tournament bracket` | `octatournament.spectate` | Open Live Bracket GUI |
| `/tournament challenge <player>` | `octatournament.challenge` | Informal 1v1 warmup duel |
| `/tournament tokens` | `default` | Check token balance |
| `/tournament prizes` | `octatournament.prizes` | View Robux prize breakdown |
| `/tournament winners` | `octatournament.admin` | View latest winners & payout status |
| `/tournament payout <player> <1\|2\|3> <PAID\|PENDING>` | `octatournament.admin` | Update CSV & payout log |
| `/tournament roblox <username>` | `default` | Set Roblox username for Robux prizes |
| `/tournament stats [player]` | `default` | View player stats |
| `/tournament cosmetics` | `default` | Toggle victory particles |
| `/tc <message>` | `octatournament.commentary` | Broadcast `[LIVE]` commentary to spectators |

## `/octa` Commands (v1 Core + Host/Check)
See `README.md` for `/octa tournament start|status|stop|reset`, `host add|remove`, `phase-1|2|3`, `pair [all]`, `spectate`, `practice`, and `/octa check`.
