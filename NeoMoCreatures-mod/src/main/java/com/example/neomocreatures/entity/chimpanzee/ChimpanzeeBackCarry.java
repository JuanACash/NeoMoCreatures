package com.example.neomocreatures.entity.chimpanzee;

import java.util.Optional;

import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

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
        boolean allowed = !chimpanzee.isBaby() && chimpanzee.isTame() && chimpanzee.isOwnedBy(player)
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
        if (chimpanzee.isBaby() || !player.isAlive() || !player.getPassengers().isEmpty()) {
            return;
        }
        chimpanzee.setOrderedToSit(false);
        chimpanzee.setInSittingPose(false);
        chimpanzee.ejectPassengers();
        chimpanzee.stopRiding();
        chimpanzee.startRiding(player, true);
        // Stays set until the player releases it, so it climbs up again after a relog.
        chimpanzee.setResumeOnOwnerBack(chimpanzee.isOwnedBy(player));
        syncPassengers(player);
    }

    /** Puts the clinging chimpanzee on the ground behind the player. */
    public static boolean release(Player player) {
        Optional<MoCChimpanzeeEntity> found = findOn(player);
        if (found.isEmpty()) {
            return false;
        }
        dropFromBack(found.get(), player);
        return true;
    }

    /** Puts the chimpanzee on the ground behind the player; a wild one waits a while before climbing again. */
    public static void dropFromBack(MoCChimpanzeeEntity chimpanzee, Player player) {
        chimpanzee.setResumeOnOwnerBack(false);
        chimpanzee.stopRiding();
        float yaw = player.yBodyRot * Mth.DEG_TO_RAD;
        chimpanzee.moveTo(player.getX() + Mth.sin(yaw) * RELEASE_BEHIND, player.getY(),
                player.getZ() - Mth.cos(yaw) * RELEASE_BEHIND, player.getYRot(), 0.0F);
        chimpanzee.getNavigation().stop();
        if (!chimpanzee.isTame()) {
            chimpanzee.startPlayerClimbCooldown();
        }
        syncPassengers(player);
    }

    /** Moves a chimpanzee that was on the player's back to the player's new dimension; it climbs up again there. */
    public static void followThroughDimension(MoCChimpanzeeEntity chimpanzee, ServerPlayer player) {
        chimpanzee.setResumeOnOwnerBack(true);
        Entity arrived = chimpanzee.changeDimension(new DimensionTransition(player.serverLevel(),
                player.position(), Vec3.ZERO, player.getYRot(), 0.0F, DimensionTransition.DO_NOTHING));
        // Boarding in the same call, as the game does with the passengers of other entities, so the
        // player's client learns about the chimpanzee and that it is on their back in one go.
        if (arrived instanceof MoCChimpanzeeEntity moved) {
            mount(moved, player);
        }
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