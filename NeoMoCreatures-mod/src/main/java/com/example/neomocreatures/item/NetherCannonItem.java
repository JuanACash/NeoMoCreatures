package com.example.neomocreatures.item;

import java.util.Optional;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;

/**
 * Ranged weapon fired with a right click. Like a bow it picks its ammunition from the inventory, taking the
 * first dynamite or fire charge it finds (the other hand first, then the inventory in slot order).
 */
public class NetherCannonItem extends ProjectileWeaponItem implements PrinceRelic {

    /** Same pace as a fully drawn bow. */
    private static final int COOLDOWN_TICKS = 20;
    private static final int PROJECTILE_RANGE = 15;
    private static final SoundEvent SHOT_SOUND = SoundEvents.FIRECHARGE_USE;

    public NetherCannonItem(Properties properties) {
        super(properties);
    }

    public static Properties properties() {
        return PrinceRelicItem.properties();
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return CannonAmmo.ANY;
    }

    @Override
    public int getDefaultProjectileRange() {
        return PROJECTILE_RANGE;
    }

    /** Required by the base class; the cannon fires through CannonAmmo, so this only mirrors the bow. */
    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity,
                                   float inaccuracy, float angle, @Nullable LivingEntity target) {
        projectile.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot() + angle, 0.0F, velocity, inaccuracy);
    }

    /** The client always passes so no hand animation plays; the server fires and consumes the use. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack cannon = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.pass(cannon);
        }

        ItemStack loaded = player.getProjectile(cannon);
        Optional<CannonAmmo> ammo = CannonAmmo.of(loaded);
        // Players in Creative mode never run out: with nothing loaded they fire dynamite.
        if (ammo.isEmpty() && player.hasInfiniteMaterials()) {
            ammo = Optional.of(CannonAmmo.DYNAMITE);
        }
        if (ammo.isEmpty()) {
            return InteractionResultHolder.fail(cannon);
        }

        if (!player.hasInfiniteMaterials()) {
            loaded.shrink(1);
        }
        ammo.get().fire(level, player);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SHOT_SOUND,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        // hurtAndBreak already ignores players in Creative mode.
        cannon.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.consume(cannon);
    }
}