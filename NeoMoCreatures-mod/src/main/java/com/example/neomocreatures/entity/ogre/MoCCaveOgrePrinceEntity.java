package com.example.neomocreatures.entity.ogre;

import com.example.neomocreatures.Config;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Cave ogre prince. Unlike the cave ogre it does not burn in daylight: it never leaves its arena. */
public class MoCCaveOgrePrinceEntity extends MoCOgrePrinceEntity {

    public MoCCaveOgrePrinceEntity(EntityType<? extends MoCCaveOgrePrinceEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public String getTextureName() {
        return "ogre_prince_cave";
    }

    /** Single-headed, matching the model of the Cave Ogre Prince. */
    @Override
    public int getOgreType() {
        return 1;
    }

    @Override
    public double getDestroyRadius() {
        return Config.MONSTERS.caveOgreStrength.get() * DESTROY_RADIUS_MULTIPLIER;
    }
}
