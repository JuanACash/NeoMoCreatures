package com.example.neomocreatures.entity.ogre;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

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
    private static final double ARMOR = 14.0D;
    /** Arena radius used when a prince was not created by a lair (spawn egg, /summon, old saves). */
    private static final int DEFAULT_ARENA_RADIUS = 16;
    /** Arm index read by the model for the swing animation: 2 = right arm. */
    protected static final int RIGHT_ARM = 2;
    /** Experience points (not levels) dropped when a player kills a prince. */
    private static final int XP_REWARD = 300;
    private static final int NETHERITE_SCRAP_MIN = 1;
    private static final int NETHERITE_SCRAP_MAX = 4;
    /** Players this close to a prince always see its health bar, even just outside the lair's circle. */
    private static final double BOSS_BAR_RANGE = 24.0D;

    @Nullable
    private PrinceLair lair;
    private LairGate gate = LairGate.none();

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(), this.getBossBarColor(), BossEvent.BossBarOverlay.PROGRESS);

    /** Original ogre type for the two-headed, hammer-wielding variant. */
    private static final int TWO_HEADED_TYPE = 2;

    /** Princes smash a wider area than the ogre of their own species. */
    protected static final double DESTROY_RADIUS_MULTIPLIER = 1.5D;

    protected MoCOgrePrinceEntity(EntityType<? extends MoCOgrePrinceEntity> type, Level level) {
        super(type, level);
    }

    protected static AttributeSupplier.Builder createPrinceAttributes(double maxHealth, double attackDamage) {
        return MoCOgreEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.ARMOR, ARMOR)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.SCALE, SCALE)
                .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1.0D);
    }

    /** Always two-headed: also correct when spawned from a structure template, which skips finalizeSpawn. */
    @Override
    public int getOgreType() {
        return TWO_HEADED_TYPE;
    }

    /** Princes ignore arrows, fire and explosion damage; every other damage source still hurts them. */
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || isArrow(source)
                || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION);
    }

    /** Tridents extend AbstractArrow but are not arrows, so they are excluded on purpose. */
    private static boolean isArrow(DamageSource source) {
        return source.getDirectEntity() instanceof AbstractArrow arrow && !(arrow instanceof ThrownTrident);
    }

    /** Stops burning and lava damage for every prince, not only the Fire one. */
    @Override
    public boolean fireImmune() {
        return true;
    }

    /** Poison is never applied, so no poison damage can ever tick. */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.getEffect().is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    /** A boss waiting in its arena must not vanish when the player walks away. */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public void assignLair(BlockPos center, int radius) {
        this.lair = new PrinceLair(center, radius);
    }

    public void assignGate(List<BlockPos> cells) {
        this.gate = new LairGate(cells);
    }

    /** Seals or reopens the lair's doorway. Does nothing on the client. */
    public void setLairSealed(boolean sealed) {
        if (this.level() instanceof ServerLevel serverLevel) {
            this.gate.setSealed(serverLevel, sealed);
        }
    }

    /** A dead prince never keeps its lair sealed. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.setLairSealed(false);
    }

    /** Lazily created at the current position so princes from any spawn path always have an arena. */
    public PrinceLair getLair() {
        if (this.lair == null) {
            this.lair = new PrinceLair(this.blockPosition(), DEFAULT_ARENA_RADIUS);
        }
        return this.lair;
    }

    public boolean isInsideLair(Entity entity) {
        return this.getLair().contains(entity);
    }

    /** Princes never aggro on sight: they only hunt players that enter their lair. */
    @Override
    protected void registerPlayerTargetGoal() {
        this.targetSelector.addGoal(2, new PrinceLairAggroGoal(this));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.getLair().save(tag);
        this.gate.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lair = PrinceLair.load(tag);
        this.gate = LairGate.load(tag);
    }

    /** Every melee attack lands with the same rubble sound as the ground smash. */
    @Override
    public boolean doHurtTarget(Entity target) {
        this.playBlockBreakSound();
        return super.doHurtTarget(target);
    }

    /** Whether this prince may never walk out of its lair. Only the Cave prince is confined. */
    protected boolean isConfinedToLair() {
        return false;
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        super.move(type, this.isConfinedToLair() ? this.limitToLair(movement) : movement);
    }

    /** Cancels the horizontal part of any step that would take the prince farther outside its lair. */
    private Vec3 limitToLair(Vec3 movement) {
        PrinceLair area = this.getLair();
        double radius = area.radius();
        double nextDistance = area.horizontalDistanceSqr(this.getX() + movement.x, this.getZ() + movement.z);
        if (nextDistance <= radius * radius || nextDistance <= area.horizontalDistanceSqr(this.getX(), this.getZ())) {
            return movement;
        }
        return new Vec3(0.0D, movement.y, 0.0D);
    }

    /** The item this prince always drops when it dies. */
    protected abstract ItemLike getSignatureDrop();

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        this.spawnAtLocation(new ItemStack(this.getSignatureDrop()));
        int scrap = NETHERITE_SCRAP_MIN + this.random.nextInt(NETHERITE_SCRAP_MAX - NETHERITE_SCRAP_MIN + 1);
        this.spawnAtLocation(new ItemStack(Items.NETHERITE_SCRAP, scrap));
    }

    @Override
    protected int getBaseExperienceReward() {
        return XP_REWARD;
    }

    /** Colour of this prince's health bar. */
    protected abstract BossEvent.BossBarColor getBossBarColor();

    /** The bar is only shown to players inside the lair, and refreshed along with the prince's health. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.updateBossBarViewers();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    /** The bar shows for anyone fighting this prince: inside its lair, close to it, or hunted by it. */
    private boolean isEngaged(ServerPlayer player) {
        return this.isInsideLair(player)
                || this.distanceToSqr(player) <= BOSS_BAR_RANGE * BOSS_BAR_RANGE
                || this.getTarget() == player;
    }

    private void updateBossBarViewers() {
        for (ServerPlayer viewer : new ArrayList<>(this.bossEvent.getPlayers())) {
            if (viewer.level() != this.level() || !this.isEngaged(viewer)) {
                this.bossEvent.removePlayer(viewer);
            }
        }
        for (ServerPlayer player : ((ServerLevel) this.level()).players()) {
            if (this.isEngaged(player)) {
                this.bossEvent.addPlayer(player);
            }
        }
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        super.remove(reason);
        this.bossEvent.removeAllPlayers();
    }

    /** Fires even when this dimension is no longer ticking, so the bar never stays stuck on a player's screen. */
    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

}
