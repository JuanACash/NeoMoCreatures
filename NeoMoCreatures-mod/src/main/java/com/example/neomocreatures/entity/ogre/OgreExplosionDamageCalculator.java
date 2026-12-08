package com.example.neomocreatures.entity.ogre;

import java.util.Optional;

import com.example.neomocreatures.init.ModTags;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** Explosion rules for ogre weapons: ogres are never hurt by each other and the lair blocks never break. */
public class OgreExplosionDamageCalculator extends ExplosionDamageCalculator {

    private static final float UNBREAKABLE_RESISTANCE = 3_600_000.0F;

    @Override
    public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
        boolean ogreFriendlyFire = explosion.getIndirectSourceEntity() instanceof MoCOgreEntity
                && entity instanceof MoCOgreEntity;
        return !ogreFriendlyFire && super.shouldDamageEntity(explosion, entity);
    }

    @Override
    public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter reader, BlockPos pos,
                                                       BlockState state, FluidState fluid) {
        if (state.is(ModTags.OGRE_UNBREAKABLE)) {
            return Optional.of(UNBREAKABLE_RESISTANCE);
        }
        return super.getBlockExplosionResistance(explosion, reader, pos, state, fluid);
    }
}