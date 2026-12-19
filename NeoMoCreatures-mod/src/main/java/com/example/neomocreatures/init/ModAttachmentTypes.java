package com.example.neomocreatures.init;

import com.example.neomocreatures.NeoMoCreatures;
import com.mojang.serialization.Codec;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachmentTypes {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, NeoMoCreatures.MODID);

    /** Game time (in ticks) until which the entity cannot be petrified again; 0 means no immunity. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> PETRIFIED_IMMUNE_UNTIL =
            ATTACHMENT_TYPES.register("petrified_immune_until",
                    () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build());

    private ModAttachmentTypes() {
    }
}