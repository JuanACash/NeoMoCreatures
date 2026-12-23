package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.gorilla.MoCGorillaEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MoCGorillaRenderer extends MobRenderer<MoCGorillaEntity, MoCGorillaModel<MoCGorillaEntity>> {

    public static final ModelLayerLocation MOC_GORILLA_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_gorilla"), "main");

    public MoCGorillaRenderer(EntityRendererProvider.Context context) {
        super(context, new MoCGorillaModel<>(context.bakeLayer(MOC_GORILLA_LAYER)), 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCGorillaEntity entity) {
        String sex = entity.hasFemaleLook() ? "female" : "male";
        return ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID,
                "textures/entity/moc_gorilla/" + entity.getVariant().texturePrefix() + "_" + sex + ".png");
    }

    @Override
    protected void renderNameTag(MoCGorillaEntity entity, Component displayName, PoseStack poseStack,
                                 MultiBufferSource buffer, int packedLight, float partialTick) {
        if (this.entityRenderDispatcher.distanceToSqr(entity)
                > TameableOverlayRenderer.NAME_AND_HEALTH_SHOW_DISTANCE_SQR) {
            return;
        }
        TameableOverlayRenderer.renderHealthBar(entity, poseStack, buffer, packedLight, this.entityRenderDispatcher);
        if (TameableOverlayRenderer.shouldRenderName(entity)) {
            super.renderNameTag(entity, displayName, poseStack, buffer, packedLight, partialTick);
        }
    }
}