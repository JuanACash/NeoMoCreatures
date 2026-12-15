package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.chimpanzee.ChimpanzeeBackCarry;
import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;
import com.example.neomocreatures.network.OpenChimpanzeeBackpackPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Reads the backpack key and asks the server to open the chests of the chimpanzee on the player's back. */
@EventBusSubscriber(modid = NeoMoCreatures.MODID, value = Dist.CLIENT)
public final class ChimpanzeeBackpackInput {

    private ChimpanzeeBackpackInput() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        // Every pending press is consumed, even if there is nothing to open.
        while (ModKeyMappings.CHIMPANZEE_BACKPACK.consumeClick()) {
            Player player = Minecraft.getInstance().player;
            if (player != null && hasBackpack(player)) {
                PacketDistributor.sendToServer(new OpenChimpanzeeBackpackPayload());
            }
        }
    }

    private static boolean hasBackpack(Player player) {
        return ChimpanzeeBackCarry.findOn(player).filter(MoCChimpanzeeEntity::hasChests).isPresent();
    }
}