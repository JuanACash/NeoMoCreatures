package com.example.neomocreatures.entity.ogre;

import com.example.neomocreatures.Config;
import com.example.neomocreatures.init.ModItems;

import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/** Green ogre prince. */
public class MoCGreenOgrePrinceEntity extends MoCOgrePrinceEntity {

    private static final double MAX_HEALTH = 350.0D;
    private static final double ATTACK_DAMAGE = 18.0D;

    public static AttributeSupplier.Builder createAttributes() {
        return createPrinceAttributes(MAX_HEALTH, ATTACK_DAMAGE);
    }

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

    @Override
    protected ItemLike getSignatureDrop() {
        return ModItems.BUILDER_HAMMER.get();
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return BossEvent.BossBarColor.GREEN;
    }

}
