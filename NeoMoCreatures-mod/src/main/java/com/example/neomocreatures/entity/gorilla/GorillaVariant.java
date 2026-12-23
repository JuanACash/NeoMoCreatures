package com.example.neomocreatures.entity.gorilla;

/** Coat variants. The albino (yeti) variant will be added here. */
public enum GorillaVariant {
    SILVERBACK("gorilla");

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
}