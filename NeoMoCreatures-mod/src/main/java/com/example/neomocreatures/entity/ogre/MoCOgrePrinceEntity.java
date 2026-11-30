package com.example.neomocreatures.entity.ogre;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * Shared behaviour of the 3 ogre princes (Green/Fire/Cave). Planned but never released in the
 * original Mo' Creatures, so there is no original data: the stats below are this port's own.
 * <p>
 * A prince is a larger, tougher, always two-headed ogre. It reuses the ogre model and renderer
 * (enlarged through {@link Attributes#SCALE}) and every ogre behaviour, including the
 * block-destroying smash, which never breaks {@code OGRE_UNBREAKABLE} blocks or obsidian.
 */
public abstract class MoCOgrePrinceEntity extends MoCOgreEntity {

    private static final double SCALE = 1.6D;
    private static final double MAX_HEALTH = 300.0D;
    private static final double ARMOR = 14.0D;
    private static final double ATTACK_DAMAGE = 14.0D;

    /** Original ogre type for the two-headed, hammer-wielding variant. */
    private static final int TWO_HEADED_TYPE = 2;

    /** Princes smash a wider area than the ogre of their own species. */
    protected static final double DESTROY_RADIUS_MULTIPLIER = 1.5D;

    protected MoCOgrePrinceEntity(EntityType<? extends MoCOgrePrinceEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCOgreEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.ARMOR, ARMOR)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE)
                .add(Attributes.SCALE, SCALE);
    }

    /** Always two-headed: also correct when spawned from a structure template, which skips finalizeSpawn. */
    @Override
    public int getOgreType() {
        return TWO_HEADED_TYPE;
    }

    /** A boss waiting in its arena must not vanish when the player walks away. */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
