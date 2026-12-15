package com.example.neomocreatures.network;

import com.example.neomocreatures.NeoMoCreatures;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client to server: the player pressed the backpack key to open the chests of the chimpanzee on their back. */
public record OpenChimpanzeeBackpackPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenChimpanzeeBackpackPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(NeoMoCreatures.MODID, "open_chimpanzee_backpack"));

    public static final StreamCodec<io.netty.buffer.ByteBuf, OpenChimpanzeeBackpackPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenChimpanzeeBackpackPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}