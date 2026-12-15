package com.example.neomocreatures.network;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client to server: the player asked to drop the chimpanzee clinging to their back. */
public record ReleaseChimpanzeePayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ReleaseChimpanzeePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "release_chimpanzee"));

    public static final StreamCodec<io.netty.buffer.ByteBuf, ReleaseChimpanzeePayload> STREAM_CODEC =
            StreamCodec.unit(new ReleaseChimpanzeePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}