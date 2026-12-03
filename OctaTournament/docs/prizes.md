# OCTA TOURNAMENT — Robux Prize System (`prizes.yml`)

Robux cannot be automatically delivered from a Paper plugin. `PrizeManager` computes Top-3 winners at tournament end, exports an auditable CSV, logs all status changes, and optionally posts to a Discord webhook.

## Default Configuration (`prizes.yml`)
- **1st Place:** `200 Robux` + `500 Tokens` + `champion_particles` + `[CHAMP]`
- **2nd Place:** `100 Robux` + `250 Tokens` + `runnerup_particles` + `[2ND]`
- **3rd Place:** `50 Robux` + `100 Tokens` + `[3RD]`

## Staff Workflow
1. Players set their Roblox username before/at join: `/tournament roblox <username>`.
2. When the final round finishes, `plugins/OctaTournament/payouts/pending_<timestamp>.csv` is generated:
   ```csv
   placement,player,roblox_username,robux,status
   1,Steve,SteveRoblox123,200,PENDING
   2,Alex,AlexRBLX,100,PENDING
   3,Notch,NotchOfficial,50,PENDING
   ```
3. Staff inspect `/tournament winners`, send the Robux manually on Roblox, and mark paid:
   ```text
   /tournament payout Steve 1 PAID
   ```
   This updates the CSV and appends an entry to `plugins/OctaTournament/payouts.log`.
