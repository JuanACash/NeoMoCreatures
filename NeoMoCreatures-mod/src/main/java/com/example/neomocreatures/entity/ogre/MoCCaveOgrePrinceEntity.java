package com.example.neomocreatures.entity.ogre;

import com.example.neomocreatures.Config;
import com.example.neomocreatures.init.ModItems;

import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Cave ogre prince. Unlike the cave ogre it does not burn in daylight: it never leaves its arena. */
public class MoCCaveOgrePrinceEntity extends MoCOgrePrinceEntity {

    private static final double MAX_HEALTH = 300.0D;
    private static final double ATTACK_DAMAGE = 10.0D;

    /** Falling farther than this many blocks counts as falling into the void and triggers an escape teleport. */
    private static final float FALL_TRIGGER_DISTANCE = 3.0F;

    private final PrinceTeleporter teleporter = new PrinceTeleporter(this);

    public static AttributeSupplier.Builder createAttributes() {
        return createPrinceAttributes(MAX_HEALTH, ATTACK_DAMAGE);
    }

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

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new CaveOgrePrinceBlinkGoal(this));
    }

    /** The melee attack always swings the right arm. */
    @Override
    protected int chooseSwingArm() {
        return RIGHT_ARM;
    }

    public PrinceTeleporter getTeleporter() {
        return this.teleporter;
    }

    /** Checked every tick, not through a goal, so the escape is immediate. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.fallDistance > FALL_TRIGGER_DISTANCE) {
            this.escapeFall();
        }
    }

    /** Teleports next to the target, or to the middle of the lair if the target is out of reach. */
    private void escapeFall() {
        LivingEntity target = this.getTarget();
        boolean escaped = (target != null && this.teleporter.teleportNear(target))
                || this.teleporter.teleportToLairCenter();
        if (escaped) {
            this.fallDistance = 0.0F;
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    /** The temple entrance is the only one wide enough for a prince, so this one must never get out. */
    @Override
    protected boolean isConfinedToLair() {
        return true;
    }

    @Override
    protected ItemLike getSignatureDrop() {
        return ModItems.STAFF_TELEPORT.get();
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return BossEvent.BossBarColor.PURPLE;
    }

}
