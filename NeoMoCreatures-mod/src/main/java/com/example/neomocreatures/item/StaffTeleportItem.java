package com.example.neomocreatures.item;

import java.util.Optional;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Instantly teleports the player to the block under the crosshair, with no cooldown and no self damage. */
public class StaffTeleportItem extends PrinceRelicItem {

    private static final double MAX_RANGE = 128.0D;
    private static final int PARTICLE_COUNT = 32;

    public StaffTeleportItem(Properties properties) {
        super(properties);
    }

    /** The client always passes so no hand animation plays; the server teleports and consumes the use. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.pass(stack);
        }

        // A mounted player cannot use the staff: teleporting would detach or desync the mount.
        if (serverPlayer.isPassenger()) {
            return InteractionResultHolder.fail(stack);
        }

        Optional<Vec3> destination = StaffTeleportTargeting.findDestination(serverPlayer, MAX_RANGE);
        if (destination.isEmpty()) {
            return InteractionResultHolder.fail(stack);
        }

        this.teleport(serverPlayer, destination.get());
        // hurtAndBreak already ignores players in Creative mode.
        stack.hurtAndBreak(1, serverPlayer, LivingEntity.getSlotForHand(hand));
        return InteractionResultHolder.consume(stack);
    }

    private void teleport(ServerPlayer player, Vec3 destination) {
        ServerLevel level = player.serverLevel();
        this.playTeleportSound(level, player.position());
        player.teleportTo(level, destination.x, destination.y, destination.z, player.getYRot(), player.getXRot());
        player.resetFallDistance();
        this.stopMomentum(player);
        this.playTeleportSound(level, destination);
        level.sendParticles(ParticleTypes.PORTAL, destination.x, destination.y + 1.0D, destination.z,
                PARTICLE_COUNT, 0.4D, 0.6D, 0.4D, 0.3D);
    }

    private void playTeleportSound(ServerLevel level, Vec3 position) {
        level.playSound(null, position.x, position.y, position.z, SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    /** Clears any leftover speed, and tells the client, so the player arrives standing still. */
    private void stopMomentum(ServerPlayer player) {
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
    }
}