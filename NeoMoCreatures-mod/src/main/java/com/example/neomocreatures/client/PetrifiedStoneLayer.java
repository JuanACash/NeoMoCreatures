package com.example.neomocreatures.client;

import com.example.neomocreatures.init.ModMobEffects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Draws a shell of stone fragments around any player that has the Petrified effect. */
public class PetrifiedStoneLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    /** LivingEntityRenderer shifts model space 1.501 blocks down before calling layers. */
    private static final double MODEL_ORIGIN_HEIGHT = 1.501D;

    private static final int NO_TINT = 0xFFFFFFFF;

    private final BlockRenderDispatcher blockRenderer;
    private final PlayerModel<AbstractClientPlayer> shell;

    public PetrifiedStoneLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                               BlockRenderDispatcher blockRenderer, PlayerModel<AbstractClientPlayer> shell) {
        super(parent);
        this.blockRenderer = blockRenderer;
        this.shell = shell;
        PetrifiedStoneShell.showBaseBodyOnly(shell);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible() || !player.hasEffect(ModMobEffects.PETRIFIED)) {
            return;
        }
        this.getParentModel().copyPropertiesTo(this.shell);
        VertexConsumer stoneBody = new UvScaleVertexConsumer(
                buffer.getBuffer(RenderType.entityCutoutNoCull(PetrifiedStoneShell.TEXTURE)),
                PetrifiedStoneShell.UV_REPEAT);
        this.shell.renderToBuffer(poseStack, stoneBody, packedLight, OverlayTexture.NO_OVERLAY, NO_TINT);

        poseStack.pushPose();
        // Undo the model's upside-down flip so the chunks are placed in upright, feet-based coordinates.
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        for (PetrifiedStoneChunk chunk : PetrifiedStoneLayout.CHUNKS) {
            poseStack.pushPose();
            chunk.applyTransform(poseStack, MODEL_ORIGIN_HEIGHT);
            this.blockRenderer.renderSingleBlock(chunk.state(), poseStack, buffer, packedLight,
                    OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}