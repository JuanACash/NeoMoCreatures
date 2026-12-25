package com.example.neomocreatures.event;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** Tags the items a player drops on death so scavengers can find them. */
@EventBusSubscriber(modid = NeoMoCreatures.MODID)
public class DeathDropMarker {

    private static final String DEATH_DROP_KEY = NeoMoCreatures.MODID + ":death_drop";

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) {
            event.getDrops().forEach(item -> item.getPersistentData().putBoolean(DEATH_DROP_KEY, true));
        }
    }

    public static boolean isDeathDrop(ItemEntity item) {
        return item.getPersistentData().getBoolean(DEATH_DROP_KEY);
    }
}