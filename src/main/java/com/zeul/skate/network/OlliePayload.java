package com.zeul.skate.network;

import com.zeul.skate.ZeulSkateMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record OlliePayload() implements CustomPayload {
    public static final Id<OlliePayload> ID = new Id<>(ZeulSkateMod.id("ollie"));
    public static final PacketCodec<RegistryByteBuf, OlliePayload> CODEC = PacketCodec.unit(new OlliePayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
