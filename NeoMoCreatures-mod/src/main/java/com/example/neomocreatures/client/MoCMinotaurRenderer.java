package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.minotaur.MoCMinotaurEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the Minotaur with one texture per coat variant. */
public class MoCMinotaurRenderer extends MobRenderer<MoCMinotaurEntity, MoCMinotaurModel<MoCMinotaurEntity>> {

    private static final EntityTextureCache TEXTURE_CACHE = new EntityTextureCache("moc_minotaur");

    public static final ModelLayerLocation MOC_MINOTAUR_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "moc_minotaur"), "main");

    private static final float SHADOW_RADIUS = 0.7F;
    /** Model is 71.8 units tall; 0.53 fits it (horn tips included) in the 2.4-block hitbox. */
    private static final float MODEL_SCALE = 0.57F;

    public MoCMinotaurRenderer(EntityRendererProvider.Context context) {
        super(context, new MoCMinotaurModel<>(context.bakeLayer(MOC_MINOTAUR_LAYER)), SHADOW_RADIUS);
    }

    @Override
    protected void scale(MoCMinotaurEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCMinotaurEntity entity) {
        return TEXTURE_CACHE.get(entity.getVariant().getTextureName());
    }
}