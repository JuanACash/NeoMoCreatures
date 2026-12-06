package com.example.neomocreatures.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import net.minecraft.core.Direction;

/** Codec for configurations that only accept a vertical growth direction ("up" or "down"). */
public final class VerticalDirection {

    public static final Codec<Direction> CODEC = Direction.CODEC.validate(direction ->
            direction.getAxis() == Direction.Axis.Y
                    ? DataResult.success(direction)
                    : DataResult.error(() -> "Expected \"up\" or \"down\" but got \"" + direction.getName() + "\""));

    private VerticalDirection() {
    }
}