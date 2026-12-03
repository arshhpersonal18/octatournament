package com.octadevs.tournament.gamemodes;

import java.util.*;

public class GameModeRegistry {
    private final Map<String, GameMode> modes = new LinkedHashMap<>();

    public void register(GameMode mode) {
        if (mode != null) {
            modes.put(mode.id().toUpperCase(), mode);
        }
    }

    public GameMode get(String id) {
        return id == null ? null : modes.get(id.toUpperCase());
    }

    public Collection<GameMode> getAll() {
        return Collections.unmodifiableCollection(modes.values());
    }

    public Set<String> getIds() {
        return Collections.unmodifiableSet(modes.keySet());
    }
}
