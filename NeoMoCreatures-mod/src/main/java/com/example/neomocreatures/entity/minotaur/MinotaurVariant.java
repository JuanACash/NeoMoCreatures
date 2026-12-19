package com.example.neomocreatures.entity.minotaur;

/** The three planned Minotaur coats. Ids are persisted in NBT, so never reorder them. */
public enum MinotaurVariant {

    BROWN(1, "minotaur_brown"),
    COW(2, "minotaur_cow"),
    BLACK(3, "minotaur_black");

    private final int id;
    private final String textureName;

    MinotaurVariant(int id, String textureName) {
        this.id = id;
        this.textureName = textureName;
    }

    public int getId() {
        return id;
    }

    public String getTextureName() {
        return textureName;
    }

    public static MinotaurVariant byId(int id) {
        for (MinotaurVariant variant : values()) {
            if (variant.id == id) {
                return variant;
            }
        }
        return BROWN;
    }
}