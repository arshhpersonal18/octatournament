# ============================================
#   OctaDevs TOURNAMENTS - Grand Sky Lobby
#   Elevation: Y = 120 (walkable at Y = 121)
#   Run with: /function octadevs:build_lobby
# ============================================

gamerule commandModificationBlockLimit 200000

# --- Clear sky area in safe chunks (< 32k blocks each) ---
fill -20 115 -20 20 128 0 air
fill -20 115 1 20 128 20 air
fill -20 129 -20 20 140 20 air

# === MAIN OCTAGONAL SKY PLATFORM (Y = 119-120) ===
# Under-hull (Y=119)
fill -15 119 -15 15 119 15 deepslate_bricks
fill -18 119 -9 18 119 9 deepslate_bricks
fill -9 119 -18 9 119 18 deepslate_bricks

# Main floor (Y=120)
fill -15 120 -15 15 120 15 polished_deepslate
fill -18 120 -9 18 120 9 polished_deepslate
fill -9 120 -18 9 120 18 polished_deepslate

# Inner quartz border ring
fill -13 120 -13 13 120 -13 smooth_quartz
fill -13 120 13 13 120 13 smooth_quartz
fill -13 120 -13 -13 120 13 smooth_quartz
fill 13 120 -13 13 120 13 smooth_quartz

# === CARDINAL WALKWAYS (Cyan & Light Blue) ===
fill -2 120 -16 2 120 16 cyan_concrete
fill -16 120 -2 16 120 2 cyan_concrete
fill -1 120 -15 1 120 15 light_blue_concrete
fill -15 120 -1 15 120 1 light_blue_concrete

# Glowing sea-lantern strips along walkways
fill 0 120 -11 0 120 -5 sea_lantern
fill 0 120 5 0 120 11 sea_lantern
fill -11 120 0 -5 120 0 sea_lantern
fill 5 120 0 11 120 0 sea_lantern
fill 0 121 -11 0 121 -5 light_blue_carpet
fill 0 121 5 0 121 11 light_blue_carpet
fill -11 121 0 -5 121 0 light_blue_carpet
fill 5 121 0 11 121 0 light_blue_carpet

# === CENTER SPAWN DAIS & BEACON ===
fill -3 120 -3 3 120 3 smooth_quartz
fill -2 120 -2 2 120 2 sea_lantern
fill -1 120 -1 1 120 1 diamond_block
# Beacon pyramid under spawn (Y=117-118)
fill -1 117 -1 1 117 1 iron_block
setblock 0 118 0 beacon
setblock 0 119 0 light_blue_stained_glass
setblock 0 120 0 light_blue_stained_glass

# === GLASS SAFETY RAILINGS AROUND PERIMETER ===
fill -15 121 -15 15 121 -15 cyan_stained_glass_pane
fill -15 121 15 15 121 15 cyan_stained_glass_pane
fill -15 121 -15 -15 121 15 cyan_stained_glass_pane
fill 15 121 -15 15 121 15 cyan_stained_glass_pane
fill -18 121 -9 -18 121 9 light_blue_stained_glass_pane
fill 18 121 -9 18 121 9 light_blue_stained_glass_pane
fill -9 121 -18 9 121 -18 light_blue_stained_glass_pane
fill -9 121 18 9 121 18 light_blue_stained_glass_pane

# === 4 NPC PAVILIONS & ARCHES ===
# 1. EAST: PvP Arena (Red theme, NPC at 13.5 122 0.5)
fill 12 120 -2 15 120 2 red_terracotta
fill 12 121 -2 14 121 2 red_concrete
setblock 13 121 0 red_glazed_terracotta
fill 12 122 -2 12 125 -2 quartz_pillar
fill 12 122 2 12 125 2 quartz_pillar
fill 12 126 -2 12 126 2 red_concrete
setblock 12 125 0 sea_lantern

# 2. WEST: BedWars (Magenta theme, NPC at -12.5 122 0.5)
fill -15 120 -2 -12 120 2 magenta_terracotta
fill -14 121 -2 -12 121 2 magenta_concrete
setblock -13 121 0 magenta_glazed_terracotta
fill -12 122 -2 -12 125 -2 quartz_pillar
fill -12 122 2 -12 125 2 quartz_pillar
fill -12 126 -2 -12 126 2 magenta_concrete
setblock -12 125 0 sea_lantern

# 3. SOUTH: SkyWars (Lime/Emerald theme, NPC at 0.5 122 13.5)
fill -2 120 12 2 120 15 green_terracotta
fill -2 121 12 2 121 14 lime_concrete
setblock 0 121 13 lime_glazed_terracotta
fill -2 122 12 -2 125 12 quartz_pillar
fill 2 122 12 2 125 12 quartz_pillar
fill -2 126 12 2 126 12 lime_concrete
setblock 0 125 12 sea_lantern

# 4. NORTH: Rules & Info (Gold/Yellow theme, NPC at 0.5 122 -12.5)
fill -2 120 -15 2 120 -12 yellow_terracotta
fill -2 121 -14 2 121 -12 yellow_concrete
setblock 0 121 -13 gold_block
fill -2 122 -12 -2 125 -12 quartz_pillar
fill 2 122 -12 2 125 -12 quartz_pillar
fill -2 126 -12 2 126 -12 yellow_concrete
setblock 0 125 -12 sea_lantern

# === 4 CORNER TOWERS & TREES ===
# NE Tower
fill 14 121 -14 15 126 -15 deepslate_brick_wall
setblock 15 127 -15 sea_lantern
setblock 14 127 -14 soul_lantern
setblock 14 125 -14 cyan_wall_banner[facing=south]

# NW Tower
fill -15 121 -14 -14 126 -15 deepslate_brick_wall
setblock -15 127 -15 sea_lantern
setblock -14 127 -14 soul_lantern
setblock -14 125 -14 cyan_wall_banner[facing=south]

# SE Tower
fill 14 121 14 15 126 15 deepslate_brick_wall
setblock 15 127 15 sea_lantern
setblock 14 127 14 soul_lantern
setblock 14 125 14 cyan_wall_banner[facing=north]

# SW Tower
fill -15 121 14 -14 126 15 deepslate_brick_wall
setblock -15 127 15 sea_lantern
setblock -14 127 14 soul_lantern
setblock -14 125 14 cyan_wall_banner[facing=north]

# Corner Trees (NE & SW) + Lamp Posts
fill 9 121 -9 9 124 -9 oak_log
fill 7 124 -11 11 124 -7 oak_leaves replace air
fill 8 125 -10 10 125 -8 oak_leaves replace air
setblock 9 126 -9 oak_leaves

fill -9 121 9 -9 124 9 oak_log
fill -11 124 7 -7 124 11 oak_leaves replace air
fill -10 125 8 -8 125 10 oak_leaves replace air
setblock -9 126 9 oak_leaves

# Corner Fountains (NW & SE)
fill -10 121 -10 -8 121 -8 smooth_quartz_stairs
setblock -9 121 -9 water
setblock -9 122 -9 sea_lantern

fill 8 121 8 10 121 10 smooth_quartz_stairs
setblock 9 121 9 water
setblock 9 122 9 sea_lantern

# === LAMP POSTS ===
setblock 5 121 5 dark_oak_fence
setblock 5 122 5 dark_oak_fence
setblock 5 123 5 lantern
setblock -5 121 5 dark_oak_fence
setblock -5 122 5 dark_oak_fence
setblock -5 123 5 lantern
setblock 5 121 -5 dark_oak_fence
setblock 5 122 -5 dark_oak_fence
setblock 5 123 -5 lantern
setblock -5 121 -5 dark_oak_fence
setblock -5 122 -5 dark_oak_fence
setblock -5 123 -5 lantern

# === SET WORLD SPAWN & GAMERULES ===
setworldspawn 0 121 0
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule doMobSpawning false
gamerule keepInventory true
gamerule announceAdvancements false
gamerule doFireTick false
gamerule mobGriefing false
gamerule showDeathMessages false
gamerule naturalRegeneration true
gamerule doInsomnia false
gamerule doPatrolSpawning false
gamerule doTraderSpawning false
gamerule doWardenSpawning false
gamerule randomTickSpeed 0
time set noon

# Teleport any online players up to the new Sky Lobby
tp @a 0.5 121.0 0.5

# === CHAMPION'S HALL PODIUM (North-West at -7, 121, -6) ===
fill -9 121 -8 -6 121 -5 gold_block
fill -8 121 -7 -7 121 -6 diamond_block
setblock -9 122 -8 sea_lantern
setblock -6 122 -8 sea_lantern
setblock -9 122 -5 sea_lantern
setblock -6 122 -5 sea_lantern

# === CENTRAL REGISTRATION NPC DAIS (0, 121, -6) ===
fill -1 120 -7 1 120 -5 gold_block
setblock 0 120 -6 beacon

# Mark v3 sky lobby as built
data modify storage octadevs:lobby built_v3 set value 1b

say §b§l★ OCTA TOURNAMENT Sky Lobby v3 built! (tournament.octadevs.fun) ★
