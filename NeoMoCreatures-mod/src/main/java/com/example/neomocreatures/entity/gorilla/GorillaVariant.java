package com.example.neomocreatures.entity.gorilla;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

/** Coat variants: the silverback and the albino (yeti) of cold places. */
public enum GorillaVariant {
    SILVERBACK("gorilla", 0.25F, 40.0D, 8.0D),
    ALBINO("gorilla_albino", 0.75F, 60.0D, 11.0D);

    private final String texturePrefix;
    private final float babyChance;
    private final double maxHealth;
    private final double attackDamage;

    GorillaVariant(String texturePrefix, float babyChance, double maxHealth, double attackDamage) {
        this.texturePrefix = texturePrefix;
        this.babyChance = babyChance;
        this.maxHealth = maxHealth;
        this.attackDamage = attackDamage;
    }

    double maxHealth() {
        return this.maxHealth;
    }

    double attackDamage() {
        return this.attackDamage;
    }

    /** Chance for each group member after the first one to spawn as a baby. */
    float babyChance() {
        return this.babyChance;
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