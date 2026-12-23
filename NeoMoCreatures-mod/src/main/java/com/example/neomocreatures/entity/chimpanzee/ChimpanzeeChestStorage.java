package com.example.neomocreatures.entity.chimpanzee;

import java.util.function.Consumer;

import com.example.neomocreatures.util.MoCInventoryUtil;
import com.example.neomocreatures.util.MountChestContainer;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Storage of the chests a chimpanzee wears. Every chest is a vanilla chest (27 slots),
 * so one chest opens as a single chest and two chests open as a double chest.
 * The number of chests lives in the entity (it must be synced); this class only holds the items.
 */
public final class ChimpanzeeChestStorage {

    public static final int MAX_CHESTS = 2;

    private static final int COLUMNS = 9;
    private static final int ROWS_PER_CHEST = 3;
    private static final int SLOTS_PER_CHEST = COLUMNS * ROWS_PER_CHEST;
    private static final String TAG_COUNT = "ChimpanzeeChestCount";
    private static final String TAG_ITEMS = "ChimpanzeeChestItems";

    private final SimpleContainer inventory;

    public ChimpanzeeChestStorage(LivingEntity carrier) {
        this.inventory = new MountChestContainer(carrier, MAX_CHESTS * SLOTS_PER_CHEST);
    }

    /** Opens the single or double chest menu for the given number of equipped chests. */
    public void openMenu(ServerPlayer player, int chestCount, Component title) {
        int rows = chestCount * ROWS_PER_CHEST;
        MenuType<ChestMenu> menuType = rows > ROWS_PER_CHEST ? MenuType.GENERIC_9x6 : MenuType.GENERIC_9x3;
        player.openMenu(new SimpleMenuProvider(
                (id, playerInventory, p) -> new ChestMenu(menuType, id, playerInventory, this.inventory, rows),
                title));
    }

    /** Hands over the chest item and everything stored in chest {@code chestIndex} (0-based), and empties it. */
    public void dropChest(int chestIndex, Consumer<ItemStack> dropper) {
        int first = chestIndex * SLOTS_PER_CHEST;
        for (int slot = first; slot < first + SLOTS_PER_CHEST; slot++) {
            dropper.accept(this.inventory.getItem(slot));
            this.inventory.setItem(slot, ItemStack.EMPTY);
        }
        dropper.accept(new ItemStack(Items.CHEST));
    }

    /** Drops every equipped chest, last one first. */
    public void dropAll(int chestCount, Consumer<ItemStack> dropper) {
        for (int index = chestCount - 1; index >= 0; index--) {
            dropChest(index, dropper);
        }
    }

    public void save(CompoundTag tag, int chestCount, HolderLookup.Provider registries) {
        tag.putInt(TAG_COUNT, chestCount);
        if (chestCount > 0) {
            tag.put(TAG_ITEMS, MoCInventoryUtil.saveSlots(this.inventory, registries));
        }
    }

    /** Loads the items and returns the number of chests that were saved (0 when there were none). */
    public int load(CompoundTag tag, HolderLookup.Provider registries) {
        int chestCount = Mth.clamp(tag.getInt(TAG_COUNT), 0, MAX_CHESTS);
        if (chestCount > 0) {
            MoCInventoryUtil.loadSlots(this.inventory, tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND), registries);
        }
        return chestCount;
    }
}