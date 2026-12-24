package com.example.neomocreatures.entity.gorilla;

import javax.annotation.Nullable;

import com.example.neomocreatures.init.ModSounds;
import com.example.neomocreatures.util.MoCInventoryUtil;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Helmet handling. The vanilla HEAD slot provides defense, saving and syncing. */
final class GorillaArmor {

    private GorillaArmor() {
        // Utility class, no instances
    }

    /** Returns null when the interaction is not about the helmet. */
    @Nullable
    static InteractionResult tryInteract(MoCGorillaEntity gorilla, Player player, ItemStack stack) {
        if (!gorilla.isTame() || gorilla.isBaby() || !gorilla.isOwnedBy(player)) {
            return null;
        }
        boolean wearing = !gorilla.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
        boolean client = gorilla.level().isClientSide;

        if (stack.is(Items.SHEARS) && wearing) {
            if (!client) {
                drop(gorilla);
                gorilla.playSound(ModSounds.HORSE_ARMOR_OFF.get(), 1.0F, 1.0F);
                stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (GorillaHelmet.of(stack).isEmpty()) {
            return null;
        }
        if (!client && !wearing) {
            gorilla.setItemSlot(EquipmentSlot.HEAD, stack.copyWithCount(1));
            gorilla.setGuaranteedDrop(EquipmentSlot.HEAD);
            MoCInventoryUtil.shrinkUnlessCreative(player, stack);
        }
        return InteractionResult.sidedSuccess(client);
    }

    static void drop(MoCGorillaEntity gorilla) {
        ItemStack helmet = gorilla.getItemBySlot(EquipmentSlot.HEAD);
        if (!helmet.isEmpty()) {
            gorilla.spawnAtLocation(helmet.copy());
            gorilla.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        }
    }
}