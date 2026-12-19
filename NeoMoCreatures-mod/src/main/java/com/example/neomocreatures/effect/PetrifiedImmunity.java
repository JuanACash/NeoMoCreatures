package com.example.neomocreatures.effect;

import com.example.neomocreatures.init.ModAttachmentTypes;

import net.minecraft.world.entity.LivingEntity;

/** Short grace period after the Petrified effect ends, during which it cannot be applied again. */
public final class PetrifiedImmunity {

    /** 3 seconds. */
    public static final int DURATION_TICKS = 3 * 20;

    private PetrifiedImmunity() {
    }

    public static boolean isImmune(LivingEntity entity) {
        return entity.level().getGameTime() < entity.getData(ModAttachmentTypes.PETRIFIED_IMMUNE_UNTIL);
    }

    public static void grant(LivingEntity entity) {
        entity.setData(ModAttachmentTypes.PETRIFIED_IMMUNE_UNTIL, entity.level().getGameTime() + DURATION_TICKS);
    }
}