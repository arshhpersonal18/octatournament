# OCTA TOURNAMENT — Online Testing & Deployment Guide (`octadeploy_v1`)

**Server:** Paper `1.21.1` (Build 133) | **Java:** OpenJDK 21 | **Clients Supported:** `1.9` – `1.21.11` (via ViaVersion + ViaBackwards)  
**Event:** OCTA TOURNAMENT (50 Players) | **Prize:** VIP RANK on `play.octadevs.fun`

---

## Which Option Should You Use?

| Feature | **Option A: Playit.gg (Your PC)** | **Option B: Aternos (Free Cloud)** |
|---------|-----------------------------------|------------------------------------|
| **Full `/octa` Tournament Plugin (`OctaTournament-1.0.0.jar`)** | **Yes (100% Working)** | No (Aternos blocks custom `.jar` uploads) |
| **Lobby, Holograms, TAB, AuthMe, ViaVersion (`1.21.11`)** | **Yes** | **Yes** |
| **Friends Join Over Internet** | **Yes** (free tunnel IP) | **Yes** (`*.aternos.me`) |
| **Best For** | Testing the **full tournament** online | Testing lobby / basic server without your PC on |

---

## Option A: Playit.gg (Recommended — Everything Working)

Playit.gg creates a free public address that forwards players directly to your local server on `127.0.0.1:25565` with **zero router port-forwarding** and **full `OctaTournament` support**.

### Step 1: Install & Create Tunnel
1. Go to [playit.gg/download](https://playit.gg/download) and download **Playit for Windows**.
2. Run the Playit app — a browser tab will open to link/claim your agent (create a free account if asked).
3. Click **Add Tunnel**:
   * **Tunnel Type:** `Minecraft Java`
   * **Local IP:** `127.0.0.1`
   * **Local Port:** `25565`
4. Copy your assigned public address (e.g., `something-word.gl.joinmc.link`).

### Step 2: Start the Server
1. Open `server/` and double-click `start.bat`.
2. Wait until the console says:
   ```text
   Done (...)! For help, type "help"
   ```
3. In the server console, give yourself OP:
   ```text
   op YourUsername
   ```

### Step 3: Join & Verify Everything Works
1. Share the Playit address (`something-word.gl.joinmc.link`) with testers. *(You can join via `localhost` or the Playit address.)*
2. First-time cracked login (AuthMe):
   ```text
   /register YourPassword YourPassword
   ```
   *(Future logins: `/login YourPassword`)*
3. Initialize the tournament:
   ```text
   /octa tournament start
   ```
4. Test the full flow:
   * Right-click the **OCTA TOURNAMENT** NPC in the lobby → teleports to Waiting Area (`1 / 50`).
   * `/octa tournament phase-1 start` → Parkour Qualification → step on gold plate → `/octa tournament phase-1 stop`.
   * `/octa tournament phase-2 start` → `/octa tournament pair` (tests 1v1 Netherite PvP + auto random BYE).
   * `/octa tournament phase-3 start` → Best-of-3 Grand Final → Champion + Fireworks.
   * `/octa tournament reward claim confirm` → `/octa tournament finish`.
   * `/octa tournament reset confirm` when ready for the next test.

> [!NOTE]
> Keep both **`start.bat`** and the **Playit** window open while friends are playing.

---

## Option B: Aternos (Lobby & Standard Plugins Testing)

> [!IMPORTANT]
> Aternos **does not allow uploading custom `.jar` plugins**, so `OctaTournament-1.0.0.jar` cannot run on Aternos. Use Aternos only to test the `Y=120` Sky Lobby, `ViaVersion` (`1.21.11`), `AuthMe`, `TAB`, `LuckPerms`, and `DecentHolograms`.

### Step 1: Create & Configure Aternos Server
1. Go to [aternos.org](https://aternos.org) → **Create** → **Java Edition**.
2. **Software:** Select **Paper/Bukkit** → Version **`1.21.1`**.
3. **Options:**
   * **Cracked:** `ON` (`online-mode=false`)
   * **Gamemode:** `Adventure`
   * **Max Players:** `50`
   * **PvP:** `ON`
   * **Command Blocks:** `ON`
   * **Allow Flight:** `ON`

### Step 2: Upload Your World
1. On your PC, compress `server/world/` into `world.zip` *(Right-click `world` → Send to → Compressed (zipped) folder)*.
   * Ensure `world/datapacks/octadevs/` is inside `world.zip`.
2. In Aternos → **Worlds** → click **Upload** next to `world` → choose `world.zip`.

### Step 3: Install Plugins from Aternos Catalog
In Aternos → **Plugins**, search and install:
* `ViaVersion`
* `ViaBackwards`
* `AuthMeReloaded`
* `LuckPerms`
* `Vault` *(or `VaultUnlocked`)*
* `EssentialsX` *(+ `EssentialsXChat`, `EssentialsXSpawn`)*
* `DecentHolograms`
* `TAB`
* `PlaceholderAPI`
* `ProtocolLib`
* `WorldEdit`
* `WorldGuard`

### Step 4: Upload Your Configs
1. **Start** the Aternos server once so it generates default plugin folders, then **Stop** it.
2. Go to Aternos → **Files → `plugins/`** and upload your local config files:
   * `plugins/AuthMe/config.yml` *(includes `/register` & `/login` allowCommands fix)*
   * `plugins/TAB/config.yml`
   * `plugins/LuckPerms/config.yml` *(includes `enable-ops: true`)*
   * `plugins/Essentials/config.yml`, `spawn.yml`, `kits.yml`
   * `plugins/DecentHolograms/holograms/welcome.yml` and `rules.yml`
   * `plugins/WorldGuard/config.yml`

### Step 5: Start & Test on Aternos
1. Click **Start** in Aternos.
2. In Aternos **Console**, run:
   ```text
   op YourUsername
   ```
3. Join with `YourServer.aternos.me` on any client (`1.21.1` – `1.21.11`) and run `/register <password> <password>`.

---

## Moving to a 50-Player Live Event Host Later

When you are ready to run the real 50-player **OCTA TOURNAMENT** 24/7 without your PC on, use a **Managed Minecraft Host** with SFTP access (6–8 GB RAM, Java 21, Paper `1.21.1`) so you can upload `plugins/OctaTournament-1.0.0.jar`. Full SFTP + domain (`play.octadevs.fun`) steps are in `DEPLOYMENT_GUIDE.md`.

---

## Quick Troubleshooting

| Problem | Fix |
|---------|-----|
| `In order to use this command you must be authenticated!` | Run `/register <pass> <pass>` (or `/login <pass>`) first. In console, `authme forcelogin <player>` bypasses it for testing. |
| `The vanilla OP system is disabled` | Ensure `enable-ops: true` and `commands-allow-op: true` in `plugins/LuckPerms/config.yml`. |
| `DirectoryLock` / `session.lock` on startup | Another server instance is already running; close/stop it first. |
| Friends on `1.21.11` can't join | Confirm both `ViaVersion-5.12.3.jar` and `ViaBackwards-5.12.3.jar` are loaded in `/plugins`. |

