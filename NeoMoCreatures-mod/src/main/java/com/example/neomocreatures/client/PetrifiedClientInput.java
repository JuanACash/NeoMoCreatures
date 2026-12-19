package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.init.ModMobEffects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Client-side input lock of the Petrified effect: no looking, no clicks, no crouching and no inventory screens. */
@EventBusSubscriber(modid = NeoMoCreatures.MODID, value = Dist.CLIENT)
public final class PetrifiedClientInput {

    /** Vanilla scales the sensitivity as 0.6 * value + 0.2; this value makes that expression zero. */
    private static final double NO_TURN_SENSITIVITY = -0.2D / 0.6D;

    private PetrifiedClientInput() {
    }

    public static boolean isPetrified() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.hasEffect(ModMobEffects.PETRIFIED);
    }

    @SubscribeEvent
    public static void onPlayerTurn(CalculatePlayerTurnEvent event) {
        if (isPetrified()) {
            event.setMouseSensitivity(NO_TURN_SENSITIVITY);
            event.setCinematicCameraEnabled(false);
        }
    }

    /** Zeroes every movement input so a petrified player can neither crouch nor steer a mount. */
    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (isPetrified()) {
            Input input = event.getInput();
            input.up = false;
            input.down = false;
            input.left = false;
            input.right = false;
            input.forwardImpulse = 0.0F;
            input.leftImpulse = 0.0F;
            input.jumping = false;
            input.shiftKeyDown = false;
        }
    }

    /** Covers attack, use item (eating, placing, opening) and pick block. */
    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (isPetrified()) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    /** Blocks inventory, chests and crafting screens; the pause menu stays available. */
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (isPetrified() && event.getNewScreen() instanceof AbstractContainerScreen<?>) {
            event.setCanceled(true);
        }
    }
}