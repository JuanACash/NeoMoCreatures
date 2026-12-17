package com.example.neomocreatures.entity;

import net.minecraft.world.entity.player.Player;

/** An entity a player can carry (head, shoulder or hand) and that must follow them across dimensions. */
public interface HeldByPlayer {

    boolean isHeld();

    Player getHolder();

    /** Puts this entity back into the carried state for the given player (server side), e.g. after a dimension change. */
    void resumeHeldBy(Player player);
}