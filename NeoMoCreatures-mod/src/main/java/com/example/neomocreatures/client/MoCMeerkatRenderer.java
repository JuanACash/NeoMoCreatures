package com.example.neomocreatures.client;

import com.example.neomocreatures.NeoMoCreatures;
import com.example.neomocreatures.entity.meerkat.MoCMeerkatEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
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
    public ResourceLocation getTextureLocation(MoCMeerkatEntity entity) {
        return TEXTURE;
    }
}