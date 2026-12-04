package com.octadevs.tournament.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerWinEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String modeId;
    private final int pointsAwarded;

    public PlayerWinEvent(Player player, String modeId, int pointsAwarded) {
        this.player = player;
        this.modeId = modeId;
        this.pointsAwarded = pointsAwarded;
    }

    public Player getPlayer() { return player; }
    public String getModeId() { return modeId; }
    public int getPointsAwarded() { return pointsAwarded; }

    @Override
    public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
