package com.example.neomocreatures.entity.chimpanzee;

import java.util.Optional;

import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Rules for a chimpanzee clinging to a player's back: who can board, and how it is released. */
public final class ChimpanzeeBackCarry {

    private static final float RELEASE_BEHIND = 0.6F;

    private ChimpanzeeBackCarry() {
    }

    /** The chimpanzee clinging to this player's back, if any. */
    public static Optional<MoCChimpanzeeEntity> findOn(Player player) {
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof MoCChimpanzeeEntity chimpanzee) {
                return Optional.of(chimpanzee);
            }
        }
        return Optional.empty();
    }

    /** Returns true when the click was a boarding attempt, so the caller stops handling it. */
    public static boolean tryMount(MoCChimpanzeeEntity chimpanzee, Player player) {
        boolean allowed = chimpanzee.isTame() && chimpanzee.isOwnedBy(player)
                && !player.isSecondaryUseActive() && !player.isSpectator()
                && player.getPassengers().isEmpty();
        if (!allowed) {
            return false;
        }
        if (!player.level().isClientSide) {
            mount(chimpanzee, player);
        }
        return true;
    }

    /** Boards the chimpanzee onto the player's back (server side), without the click rules. */
    public static void mount(MoCChimpanzeeEntity chimpanzee, Player player) {
        if (!player.getPassengers().isEmpty()) {
            return;
        }
        chimpanzee.setOrderedToSit(false);
        chimpanzee.setInSittingPose(false);
        chimpanzee.ejectPassengers();
        chimpanzee.stopRiding();
        chimpanzee.startRiding(player, true);
        // Stays set until the player releases it, so it climbs up again after a relog.
        chimpanzee.setResumeOnOwnerBack(true);
        syncPassengers(player);
    }

    /** Puts the clinging chimpanzee on the ground behind the player. */
    public static boolean release(Player player) {
        Optional<MoCChimpanzeeEntity> found = findOn(player);
        if (found.isEmpty()) {
            return false;
        }
        MoCChimpanzeeEntity chimpanzee = found.get();
        chimpanzee.setResumeOnOwnerBack(false);
        chimpanzee.stopRiding();
        float yaw = player.yBodyRot * Mth.DEG_TO_RAD;
        chimpanzee.moveTo(player.getX() + Mth.sin(yaw) * RELEASE_BEHIND, player.getY(),
                player.getZ() - Mth.cos(yaw) * RELEASE_BEHIND, player.getYRot(), 0.0F);
        chimpanzee.getNavigation().stop();
        syncPassengers(player);
        return true;
    }

    /** Opens the chests of the chimpanzee on the player's back, if it is theirs and wears any. */
    public static boolean openBackpack(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        Optional<MoCChimpanzeeEntity> found = findOn(player);
        if (found.isEmpty() || !found.get().hasChests() || !found.get().isOwnedBy(player)) {
            return false;
        }
        found.get().openChestMenu(serverPlayer);
        return true;
    }

    /** Makes sure the player's own client learns about the change in passengers. */
    private static void syncPassengers(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetPassengersPacket(serverPlayer));
        }
    }
}