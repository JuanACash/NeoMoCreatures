package com.example.neomocreatures.item;

import java.util.Optional;
import java.util.function.Predicate;

import com.example.neomocreatures.entity.ogre.OgreDynamiteEntity;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The two kinds of ammunition the Nether Cannon accepts, and how each one is fired. */
enum CannonAmmo {

    /** The strongest ammunition: the same dynamite the Fire Ogre Prince fires from its own cannon. */
    DYNAMITE {
        @Override
        boolean accepts(ItemStack stack) {
            return stack.is(Items.TNT);
        }

        @Override
        void fire(Level level, Player player) {
            OgreDynamiteEntity dynamite = new OgreDynamiteEntity(level, player);
            dynamite.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, DYNAMITE_SPEED, 1.0F);
            level.addFreshEntity(dynamite);
        }
    },

    /** Weaker, but it flies like a ghast fireball and can be hit back at whoever fired it. */
    FIRE_CHARGE {
        @Override
        boolean accepts(ItemStack stack) {
            return stack.is(Items.FIRE_CHARGE);
        }

        @Override
        void fire(Level level, Player player) {
            Vec3 look = player.getLookAngle();
            LargeFireball fireball = new LargeFireball(level, player, look, FIREBALL_EXPLOSION_POWER);
            fireball.setPos(player.getEyePosition().add(look.scale(FIREBALL_SPAWN_DISTANCE)));
            level.addFreshEntity(fireball);
        }
    };

    private static final float DYNAMITE_SPEED = 1.5F;
    /** A ghast fireball explodes with power 1; dynamite explodes with 3. */
    private static final int FIREBALL_EXPLOSION_POWER = 1;
    private static final double FIREBALL_SPAWN_DISTANCE = 1.5D;

    abstract boolean accepts(ItemStack stack);

    abstract void fire(Level level, Player player);

    /** Matches any item the cannon can load, in the form the vanilla ammo search needs. */
    static final Predicate<ItemStack> ANY = stack -> of(stack).isPresent();

    static Optional<CannonAmmo> of(ItemStack stack) {
        for (CannonAmmo ammo : values()) {
            if (ammo.accepts(stack)) {
                return Optional.of(ammo);
            }
        }
        return Optional.empty();
    }
}