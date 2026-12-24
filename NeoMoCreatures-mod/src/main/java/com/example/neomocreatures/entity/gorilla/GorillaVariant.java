package com.example.neomocreatures.entity.gorilla;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

/** Coat variants: the silverback and the albino (yeti) of cold places. */
public enum GorillaVariant {
    SILVERBACK("gorilla"),
    ALBINO("gorilla_albino");

    private final String texturePrefix;

    GorillaVariant(String texturePrefix) {
        this.texturePrefix = texturePrefix;
    }

    public String texturePrefix() {
        return this.texturePrefix;
    }

    public static GorillaVariant byOrdinal(int ordinal) {
        GorillaVariant[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : SILVERBACK;
    }

    /** Yetis appear wherever it is cold enough to snow. */
    static GorillaVariant forLocation(LevelReader level, BlockPos pos) {
        return level.getBiome(pos).is(GorillaSpawnRules.YETI_BIOMES) ? ALBINO : SILVERBACK;
    }

}