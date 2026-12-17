package com.example.neomocreatures.event;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.HeldByPlayer;
import com.example.neomocreatures.util.PetCarryUtil;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Carried pets are not passengers, so the game leaves them behind when their holder changes
 * dimension (and they drop). They are remembered before the trip and moved after the player.
 */
@EventBusSubscriber(modid = NeoMoCreatures.MODID)
public final class HeldPetDimensionHandler {

    /** What each player was carrying when they started travelling to another dimension. */
    private static final Map<UUID, List<Entity>> DEPARTURES = new HashMap<>();

    private HeldPetDimensionHandler() {
    }

    @SubscribeEvent
    public static void onTravel(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        List<Entity> carried = PetCarryUtil.findHeldBy(player);
        if (carried.isEmpty()) {
            DEPARTURES.remove(player.getUUID());
        } else {
            DEPARTURES.put(player.getUUID(), carried);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        List<Entity> carried = DEPARTURES.remove(player.getUUID());
        if (carried == null) {
            return;
        }
        for (Entity pet : carried) {
            if (!pet.isRemoved()) {
                followThroughDimension(pet, player);
            }
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        DEPARTURES.remove(event.getEntity().getUUID());
    }

    /** Moves the pet to the player's new dimension and carries it again there. */
    private static void followThroughDimension(Entity pet, ServerPlayer player) {
        Entity arrived = pet.changeDimension(new DimensionTransition(player.serverLevel(),
                player.position(), Vec3.ZERO, player.getYRot(), 0.0F, DimensionTransition.DO_NOTHING));
        if (arrived instanceof HeldByPlayer moved) {
            moved.resumeHeldBy(player);
        }
    }
}