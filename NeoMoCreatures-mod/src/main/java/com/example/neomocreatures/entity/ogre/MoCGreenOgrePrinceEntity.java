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

    /** Single-headed, matching the model of the Green Ogre Prince. */
    @Override
    public int getOgreType() {
        return 1;
    }

    @Override
    public double getDestroyRadius() {
        return Config.MONSTERS.ogreStrength.get() * DESTROY_RADIUS_MULTIPLIER;
    }
}
