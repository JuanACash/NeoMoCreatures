package com.example.neomocreatures.item;

import java.util.Optional;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Hits like a diamond sword but swings like a diamond axe, and places the first hotbar block wherever the
 * player is looking, up to a long range.
 */
public class BuilderHammerItem extends AxeItem implements PrinceRelic {

    /** Attack damage bonus of a diamond sword (the tier adds its own bonus on top). */
    private static final float SWORD_ATTACK_DAMAGE = 3.0F;
    /** Attack speed modifier of a diamond axe: 1.0 attacks per second. */
    private static final float AXE_ATTACK_SPEED = -3.0F;
    private static final double MAX_RANGE = 128.0D;
    private static final float PICKUP_SOUND_VOLUME = 0.5F;

    public BuilderHammerItem(Properties properties) {
        super(Tiers.DIAMOND, properties);
    }

    public static Properties properties() {
        return new Properties().attributes(AxeItem.createAttributes(Tiers.DIAMOND, SWORD_ATTACK_DAMAGE, AXE_ATTACK_SPEED));
    }

    /** Right click is for building, so the axe's log stripping and scraping is turned off. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    /** Both sides plan the placement so the result is predicted; only the server changes the world. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack hammer = player.getItemInHand(hand);
        Optional<HammerPlacement> placement = HammerPlacement.plan(player, hand, MAX_RANGE);
        if (placement.isEmpty()) {
            return InteractionResultHolder.fail(hammer);
        }

        if (!level.isClientSide) {
            placement.get().place(player);
            // hurtAndBreak already ignores players in Creative mode.
            hammer.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS, PICKUP_SOUND_VOLUME, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(hammer, level.isClientSide());
    }
}