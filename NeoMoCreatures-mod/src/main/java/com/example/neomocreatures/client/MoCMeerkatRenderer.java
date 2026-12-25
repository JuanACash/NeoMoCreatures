package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.meerkat.MoCMeerkatEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MoCMeerkatRenderer extends MobRenderer<MoCMeerkatEntity, MoCMeerkatModel<MoCMeerkatEntity>> {

    public static final ModelLayerLocation MOC_MEERKAT_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_meerkat"), "main");

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            NeoMoCreatures.MODID, "textures/entity/moc_meerkat/meerkat.png");

    public MoCMeerkatRenderer(EntityRendererProvider.Context context) {
        super(context, new MoCMeerkatModel<>(context.bakeLayer(MOC_MEERKAT_LAYER)), 0.35F);
    }

    @Override
    protected void scale(MoCMeerkatEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.translate(0.0F, entity.getBurrowState().sinkOffset(), 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getBurrowState().tiltDegrees()));
    }

    @Override
    public ResourceLocation getTextureLocation(MoCMeerkatEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(MoCMeerkatEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        boolean shifted = HeldPetRenderOffset.push(entity, partialTick, poseStack);
        HeldPetRenderOffset.alignYaw(entity, partialTick);
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
        if (shifted) {
            poseStack.popPose();
        }
    }

    @Override
    protected void renderNameTag(MoCMeerkatEntity entity, Component displayName, PoseStack poseStack,
                                 MultiBufferSource buffer, int packedLight, float partialTick) {
        if (this.entityRenderDispatcher.distanceToSqr(entity) > TameableOverlayRenderer.NAME_AND_HEALTH_SHOW_DISTANCE_SQR) {
            return;
        }
        TameableOverlayRenderer.renderHealthBar(entity, poseStack, buffer, packedLight, this.entityRenderDispatcher);
        if (TameableOverlayRenderer.shouldRenderName(entity)) {
            super.renderNameTag(entity, displayName, poseStack, buffer, packedLight, partialTick);
        }
    }
}