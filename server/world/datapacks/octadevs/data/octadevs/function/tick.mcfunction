# Tick function - runs every tick
# Welcome title for new players (plays once on join)
execute as @a[tag=!octadevs.welcomed] run function octadevs:welcome

# Void / terrain safety: keep lobby players on the Sky Lobby (if below Y=105, tp to spawn)
execute as @a[y=-64,dy=169] run tp @s 0.5 121.0 0.5
