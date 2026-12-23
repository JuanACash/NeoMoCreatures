package com.example.neomocreatures.entity.gorilla;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Dust and sound of the block hit in front of an entity. */
final class GroundImpactEffect {

    private static final double REACH = 1.3D;
    private static final int PARTICLE_COUNT = 60;

    private GroundImpactEffect() {
    }

    static void spawn(ServerLevel level, LivingEntity source) {
        Vec3 hit = source.position().add(Vec3.directionFromRotation(0.0F, source.yBodyRot).scale(REACH));
        BlockPos pos = BlockPos.containing(hit.x, source.getY() - 0.2D, hit.z);
        BlockState state = level.getBlockState(pos);
        if (state.getRenderShape() == RenderShape.INVISIBLE) {
            return;
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                hit.x, source.getY() + 0.1D, hit.z, PARTICLE_COUNT, 0.5D, 0.1D, 0.5D, 0.15D);

        SoundType sound = state.getSoundType(level, pos, source);
        level.playSound(null, pos, sound.getBreakSound(), SoundSource.NEUTRAL, 1.0F, sound.getPitch() * 0.7F);
    }
}