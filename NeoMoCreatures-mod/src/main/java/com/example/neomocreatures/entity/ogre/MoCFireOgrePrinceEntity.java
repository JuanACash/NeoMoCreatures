package com.example.neomocreatures.entity.ogre;

import com.example.neomocreatures.Config;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Fire ogre prince: ignites the ground it breaks and is immune to fire, like the fire ogre. */
public class MoCFireOgrePrinceEntity extends MoCOgrePrinceEntity {

    public MoCFireOgrePrinceEntity(EntityType<? extends MoCFireOgrePrinceEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public String getTextureName() {
        return "ogre_prince_fire";
    }

    @Override
    public double getDestroyRadius() {
        return Config.MONSTERS.fireOgreStrength.get() * DESTROY_RADIUS_MULTIPLIER;
    }

    @Override
    public boolean isFireStarter() {
        return true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }
}
