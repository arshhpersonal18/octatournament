# OCTA TOURNAMENT — Managed Hosting Deployment Guide

This guide explains how to deploy your local **OCTA TOURNAMENT** server to a **Managed Minecraft Hosting Provider** (e.g., Apex Hosting, Shockbyte, BisectHosting, Bloom.host, PebbleHost, Sparked Host, etc.).

---

## 1. Required Server Specifications

* **Minecraft Version:** `1.21.1`
* **Server Software:** `Paper 1.21.1` (Build 133)
* **Java Version:** **Java 21** (OpenJDK 21 LTS)
* **Recommended RAM:** **6–8 GB** for 50 simultaneous tournament players
* **Storage:** SSD / NVMe (at least 10 GB)
* **CPU:** High single-thread performance (Ryzen 5000/7000/9000 or Intel Core i9/Xeon equivalent)
* **Network:** DDoS protection enabled

---

## 2. Files & Folders to Upload

Upload the contents of `server/` **to the root directory** of your managed host (via SFTP such as FileZilla / WinSCP):

### Required Root Files:
* `paper-1.21.1-133.jar` *(rename to `server.jar` if your host panel requires it)*
* `eula.txt`
* `server.properties`
* `bukkit.yml`
* `spigot.yml`
* `config/` *(Paper global & world configs)*

### Required Folders:
* `world/` *(contains your Sky Lobby, `octadevs` datapack, and region/player data)*
* `plugins/` *(all 16 plugin JARs + all plugin config folders, including `OctaTournament/`)*

### Do NOT Upload:
* `logs/` *(optional; old local logs)*
* `cache/` *(Paper regenerates this on boot)*
* `OctaTournament/` source folder *(only `plugins/OctaTournament-1.0.0.jar` and `plugins/OctaTournament/config.yml` are needed on the server)*

---

## 3. Hosting Panel Configuration

1. **Select Software:** Choose **Paper 1.21.1** in your host's control panel (or Custom JAR pointing to `paper-1.21.1-133.jar`).
2. **Select Java Version:** Set Java to **Java 21**.
3. **Startup Command (Managed Panel):**
   Most managed hosts auto-configure this. If editable, use:
   ```text
   java -Xms4G -Xmx6G -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:+AlwaysPreTouch -jar paper-1.21.1-133.jar --nogui
   ```
4. **Server Port & IP:**
   Leave `server-ip=` blank in `server.properties` and use the port assigned by your managed host (usually `25565` or a dedicated port).
5. **Cracked / Offline Mode:**
   Verify `online-mode=false` in `server.properties` (already set) and keep `AuthMe-6.0.1-Spigot-1.21.jar` installed.

---

## 4. Connecting a Custom Domain (e.g., `play.octadevs.fun`)

1. If your host assigns a **default port `25565`**:
   * Add an **A Record** in your DNS provider (e.g., Cloudflare):
     * Name: `play` (or subdomain)
     * Target: `<Your Server IP>`
     * Proxy status: **DNS Only** (gray cloud in Cloudflare — Minecraft does not work through HTTP proxy).
2. If your host assigns a **non-25565 port** (e.g., `25589`):
   * Add an **A Record** pointing `mc.octadevs.fun` -> `<Server IP>` (DNS Only)
   * Add an **SRV Record**:
     * Service: `_minecraft`
     * Protocol: `_tcp`
     * Name: `play`
     * Priority: `0`, Weight: `5`, Port: `25589`, Target: `mc.octadevs.fun`

---

## 5. Post-Deployment Verification Checklist

1. Start the server from your host's console and verify all 16 plugins load with `Done (...)!`.
2. Run `op <YourUsername>` in the host console.
3. Join via your host IP / domain (works on **1.21.1–1.21.11** via ViaVersion).
4. Run `/octa tournament start` and verify:
   * Lobby **OCTA TOURNAMENT** NPC + hologram appear.
   * Right-clicking the NPC teleports you to the Waiting Area and updates `1 / 50`.
   * Run `/octa tournament reset confirm` after testing so registration starts clean for your live event!

