# ============================================
#   Lobby Ambient Effects
#   Runs every 100 ticks (5 seconds) for atmosphere
# ============================================

# Ambient particles at spawn
execute at @a run particle minecraft:end_rod ~ ~3 ~ 5 3 5 0.01 5 normal

# Ambient sound (soft background every 5s to random players)
execute as @r[limit=1] at @s run playsound minecraft:block.amethyst_block.chime ambient @s ~ ~ ~ 0.3 1.2

