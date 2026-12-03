# ============================================
#   Welcome Function - OCTA TOURNAMENT
#   Runs once per player on join
# ============================================

tag @s add octadevs.welcomed

# Welcome Title Screen
title @s times 20 80 30
title @s title {"text":"★ OCTA TOURNAMENT ★","color":"aqua","bold":true}
title @s subtitle {"text":"tournament.octadevs.fun","color":"gold","bold":true}

# Welcome Sound Effects
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2

# Welcome Chat Message
tellraw @s ""
tellraw @s {"text":"━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━","color":"dark_aqua"}
tellraw @s [{"text":"   ★ ","color":"aqua","bold":true},{"text":"OCTA TOURNAMENT","color":"white","bold":true},{"text":" ★","color":"aqua","bold":true}]
tellraw @s {"text":"   50-Player 7-Round Championship","color":"gray"}
tellraw @s {"text":"   Prizes: 200/100/50 Robux + VIP on play.octadevs.fun","color":"gold"}
tellraw @s {"text":"   Right-click the OCTA TOURNAMENT NPC to register!","color":"yellow"}
tellraw @s {"text":"   IP: tournament.octadevs.fun","color":"aqua"}
tellraw @s {"text":"━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━","color":"dark_aqua"}
tellraw @s ""

# Particle effects around spawn
particle minecraft:end_rod ~ ~2 ~ 3 2 3 0.02 40 force @s
