# Runs once on server/datapack load
# Builds the Y=120 Sky Lobby automatically if it hasn't been built yet
execute unless data storage octadevs:lobby {built_v2:1b} run function octadevs:build_lobby
