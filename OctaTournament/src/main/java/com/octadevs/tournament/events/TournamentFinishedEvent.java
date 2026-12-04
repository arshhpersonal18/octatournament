package com.octadevs.tournament.events;

import com.octadevs.tournament.prizes.TournamentResult;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.List;

public class TournamentFinishedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final List<TournamentResult> topPlacements;

    public TournamentFinishedEvent(List<TournamentResult> topPlacements) {
        this.topPlacements = topPlacements;
    }

    public List<TournamentResult> getTopPlacements() { return topPlacements; }

    @Override
    public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
