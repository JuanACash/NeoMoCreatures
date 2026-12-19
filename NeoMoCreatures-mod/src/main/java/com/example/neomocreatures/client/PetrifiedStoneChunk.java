package com.example.neomocreatures.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.world.level.block.state.BlockState;

/** One stone fragment stuck to a petrified body. Positions are in blocks, measured from the feet. */
public record PetrifiedStoneChunk(float x, float y, float z, float size,
                                  float yawDegrees, float pitchDegrees, float rollDegrees,
                                  BlockState state) {

    /** Moves the pose to this chunk so a unit block can be drawn centred on it. */
    public void applyTransform(PoseStack poseStack, double modelOriginHeight) {
        poseStack.translate(this.x, this.y - modelOriginHeight, this.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(this.yawDegrees));
        poseStack.mulPose(Axis.XP.rotationDegrees(this.pitchDegrees));
        poseStack.mulPose(Axis.ZP.rotationDegrees(this.rollDegrees));
        poseStack.scale(this.size, this.size, this.size);
        poseStack.translate(-0.5D, -0.5D, -0.5D);
    }
}