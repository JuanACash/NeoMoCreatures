package com.example.neomocreatures.client;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Multiplies every texture coordinate by a fixed factor. With a repeating texture this tiles it over
 * a model UV layout (e.g. a 16x16 block texture over the 64x64 player skin layout).
 */
public class UvScaleVertexConsumer implements VertexConsumer {

    private final VertexConsumer delegate;
    private final float scale;

    public UvScaleVertexConsumer(VertexConsumer delegate, float scale) {
        this.delegate = delegate;
        this.scale = scale;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        this.delegate.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        this.delegate.setColor(r, g, b, a);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        this.delegate.setUv(u * this.scale, v * this.scale);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        this.delegate.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        this.delegate.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        this.delegate.setNormal(x, y, z);
        return this;
    }
}