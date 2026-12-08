package com.example.neomocreatures.entity.ogre;

import com.example.neomocreatures.Config;
import com.example.neomocreatures.init.ModItems;

import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Fire ogre prince: ignites the ground it breaks and is immune to fire, like the fire ogre. */
public class MoCFireOgrePrinceEntity extends MoCOgrePrinceEntity {

    private static final double MAX_HEALTH = 300.0D;
    private static final double ATTACK_DAMAGE = 13.0D;

    /** Cannon muzzle position in blocks at scale 1, read from the model layer (left flank, in front, chest height). */
    private static final double CANNON_LEFT_OFFSET = 0.8D;
    private static final double CANNON_FORWARD_OFFSET = 0.95D;
    private static final double CANNON_HEIGHT = 1.65D;

    public static AttributeSupplier.Builder createAttributes() {
        return createPrinceAttributes(MAX_HEALTH, ATTACK_DAMAGE);
    }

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
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new FireOgrePrinceCannonGoal(this));
    }

    /** The melee attack always swings the cleaver arm (right). */
    @Override
    protected int chooseSwingArm() {
        return RIGHT_ARM;
    }

    /** World position of the cannon muzzle, following the body rotation and the prince's scale. */
    public Vec3 getCannonMuzzle() {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double scale = this.getScale();
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
        Vec3 left = new Vec3(Mth.cos(yaw), 0.0D, Mth.sin(yaw));
        return this.position()
                .add(forward.scale(CANNON_FORWARD_OFFSET * scale))
                .add(left.scale(CANNON_LEFT_OFFSET * scale))
                .add(0.0D, CANNON_HEIGHT * scale, 0.0D);
    }

    @Override
    protected ItemLike getSignatureDrop() {
        return ModItems.NETHER_CANNON.get();
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return BossEvent.BossBarColor.RED;
    }

}
