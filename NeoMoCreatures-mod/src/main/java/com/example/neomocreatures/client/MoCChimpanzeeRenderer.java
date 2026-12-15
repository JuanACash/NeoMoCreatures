package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.chimpanzee.MoCChimpanzeeEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MoCChimpanzeeRenderer extends MobRenderer<MoCChimpanzeeEntity, MoCChimpanzeeModel> {

    public static final ModelLayerLocation MOC_CHIMPANZEE_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_chimpanzee"), "main");

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "textures/entity/moc_chimpanzee/chimpanzee.png");

    private static final ResourceLocation BABY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "textures/entity/moc_chimpanzee/chimpanzee_baby.png");

    public MoCChimpanzeeRenderer(EntityRendererProvider.Context context) {
        super(context, new MoCChimpanzeeModel(context.bakeLayer(MOC_CHIMPANZEE_LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCChimpanzeeEntity entity) {
        return entity.isBaby() ? BABY_TEXTURE : TEXTURE;
    }

    @Override
    protected void setupRotations(MoCChimpanzeeEntity entity, PoseStack poseStack, float bob, float yBodyRot,
                                  float partialTick, float scale) {
        // On a player's back the chimpanzee uses its own lagging heading instead of the player's body yaw.
        float bodyYaw = entity.isOnPlayerBack() ? entity.getClingYaw(partialTick) : yBodyRot;
        super.setupRotations(entity, poseStack, bob, bodyYaw, partialTick, scale);
    }

    @Override
    public boolean shouldRender(MoCChimpanzeeEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return !isOnCameraBackInFirstPerson(entity) && super.shouldRender(entity, frustum, camX, camY, camZ);
    }

    /** The chimpanzee clinging to the local player is hidden from their own first-person view. */
    private static boolean isOnCameraBackInFirstPerson(MoCChimpanzeeEntity entity) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.options.getCameraType().isFirstPerson()
                && entity.getVehicle() != null
                && entity.getVehicle() == minecraft.getCameraEntity();
    }

    @Override
    protected void renderNameTag(MoCChimpanzeeEntity entity, Component displayName, PoseStack poseStack,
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