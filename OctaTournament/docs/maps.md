# OCTA TOURNAMENT — Map Pool (`maps.yml`)

Configured maps (13 total, 12 tournament maps + `free_for_all`):

| Map ID | Mode | Features |
|--------|------|----------|
| `spiral` | `PARKOUR` | Quartz spiral, finish plate |
| `nether_run` | `PARKOUR` | Nether brick course |
| `ice_arena` | `SPLEEF` | 3 snow layers |
| `lava_pit` | `SPLEEF` | 2 snow layers, lava hazard |
| `forest_ruins` | `SURVIVAL_GAMES` | 32 loot chests, border shrink |
| `desert_outpost` | `SURVIVAL_GAMES` | 32 loot chests, border shrink |
| `colosseum` | `DUEL_BRACKET` | Opposing duel spawns |
| `sky_platform` | `SUMO` | Radius 6, eliminate below Y=118 |
| `temple` | `KING_OF_HILL` | Hill center + radius 4 |
| `volcano` | `KING_OF_HILL` | Hill center + radius 4 |
| `end_citadel` | `END_WAR` | Dragon Egg + crystals |
| `block_party_grid` | `BLOCK_PARTY` | Color grid radius 10 |
| `free_for_all` | `DUEL_BRACKET` | Informal `/tournament challenge` arena |

## How to Add a Map
Add an entry under `maps:` in `plugins/OctaTournament/maps.yml` with `mode`, `world`, `min_players`, `max_players`, `spawns`, `region`, and optional `features`.
