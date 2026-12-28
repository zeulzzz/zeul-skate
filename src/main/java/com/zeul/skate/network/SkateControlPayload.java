package com.zeul.skate.network;

import com.zeul.skate.ZeulSkateMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SkateControlPayload(boolean forward, boolean back, boolean left, boolean right) implements CustomPayload {
    public static final Id<SkateControlPayload> ID = new Id<>(ZeulSkateMod.id("control"));
    public static final PacketCodec<RegistryByteBuf, SkateControlPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, SkateControlPayload::forward,
            PacketCodecs.BOOL, SkateControlPayload::back,
            PacketCodecs.BOOL, SkateControlPayload::left,
            PacketCodecs.BOOL, SkateControlPayload::right,
            SkateControlPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
