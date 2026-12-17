package com.example.neomocreatures.event;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.chimpanzee.ChimpanzeeBackCarry;
import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * The game drops a player's passengers when they change dimension. The chimpanzee is a backpack, so it
 * is moved to the new dimension after the player and climbs back up there.
 */
@EventBusSubscriber(modid = NeoMoCreatures.MODID)
public final class ChimpanzeeDimensionHandler {

    private static final double SEARCH_RADIUS = 4.0D;

    /** Where a player left from and the chimpanzee that was on their back at that moment (null if none). */
    private record Departure(Vec3 position, MoCChimpanzeeEntity chimpanzee) {
    }

    private static final Map<UUID, Departure> DEPARTURES = new HashMap<>();

    private ChimpanzeeDimensionHandler() {
    }

    @SubscribeEvent
    public static void onTravel(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MoCChimpanzeeEntity onBack = ChimpanzeeBackCarry.findOn(player)
                    .filter(chimpanzee -> chimpanzee.isOwnedBy(player))
                    .orElse(null);
            DEPARTURES.put(player.getUUID(), new Departure(player.position(), onBack));
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Departure departure = DEPARTURES.remove(player.getUUID());
        if (departure == null) {
            return;
        }
        MoCChimpanzeeEntity chimpanzee = departure.chimpanzee();
        if (chimpanzee == null || chimpanzee.isRemoved()) {
            chimpanzee = findLeftBehind(player, event.getFrom(), departure.position());
        }
        if (chimpanzee != null) {
            ChimpanzeeBackCarry.followThroughDimension(chimpanzee, player);
        }
    }

    /** Fallback: a chimpanzee of this player that was left near where they departed. */
    private static MoCChimpanzeeEntity findLeftBehind(ServerPlayer player, ResourceKey<Level> from, Vec3 position) {
        ServerLevel oldLevel = player.server.getLevel(from);
        if (oldLevel == null) {
            return null;
        }
        AABB area = new AABB(position, position).inflate(SEARCH_RADIUS);
        // The owner already left that dimension, so isOwnedBy would say "nobody": compare the UUID instead.
        return oldLevel.getEntitiesOfClass(MoCChimpanzeeEntity.class, area,
                        chimpanzee -> player.getUUID().equals(chimpanzee.getOwnerUUID())
                                && chimpanzee.isResumingOnOwnerBack())
                .stream()
                .findFirst()
                .orElse(null);
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        DEPARTURES.remove(event.getEntity().getUUID());
    }
}