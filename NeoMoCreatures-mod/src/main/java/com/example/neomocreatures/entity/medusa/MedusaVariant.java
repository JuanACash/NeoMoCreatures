package com.example.neomocreatures.entity.medusa;

/** Medusa A/B/C as listed on the wiki: same model, different palette and armour metal. */
public enum MedusaVariant {

    A(1, "medusa_a"),
    B(2, "medusa_b"),
    C(3, "medusa_c");

    private final int id;
    private final String textureName;

    MedusaVariant(int id, String textureName) {
        this.id = id;
        this.textureName = textureName;
    }

    public int getId() {
        return id;
    }

    public String getTextureName() {
        return textureName;
    }

    public static MedusaVariant byId(int id) {
        for (MedusaVariant variant : values()) {
            if (variant.id == id) {
                return variant;
            }
        }
        return A;
    }
}