package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.chimpanzee.ChimpanzeeBackCarry;
import com.example.neomocreatures.network.ReleaseChimpanzeePayload;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Sneak + use while a chimpanzee clings to the player's back drops it, wherever the player is
 * pointing (air, block or entity). It is read on the client because an empty-hand click in the air
 * never reaches the server.
 */
@EventBusSubscriber(modid = NeoMoCreatures.MODID, value = Dist.CLIENT)
public final class ChimpanzeeReleaseInput {

    private ChimpanzeeReleaseInput() {
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.isShiftKeyDown() || ChimpanzeeBackCarry.findOn(player).isEmpty()) {
            return;
        }
        // The click is consumed, so it does not also open a block or use the item.
        event.setCanceled(true);
        event.setSwingHand(false);
        if (event.getHand() == InteractionHand.MAIN_HAND) {
            PacketDistributor.sendToServer(new ReleaseChimpanzeePayload());
        }
    }
}