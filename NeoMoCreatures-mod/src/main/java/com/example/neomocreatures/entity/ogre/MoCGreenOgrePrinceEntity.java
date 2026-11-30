package com.example.neomocreatures.entity.ogre;

import com.example.neomocreatures.Config;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Green ogre prince. */
public class MoCGreenOgrePrinceEntity extends MoCOgrePrinceEntity {

    public MoCGreenOgrePrinceEntity(EntityType<? extends MoCGreenOgrePrinceEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public String getTextureName() {
        return "ogre_prince_green";
    }

    @Override
    public double getDestroyRadius() {
        return Config.MONSTERS.ogreStrength.get() * DESTROY_RADIUS_MULTIPLIER;
    }
}
