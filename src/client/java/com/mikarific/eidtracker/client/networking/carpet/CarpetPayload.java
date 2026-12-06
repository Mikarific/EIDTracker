package com.mikarific.eidtracker.client.networking.carpet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record CarpetPayload(CompoundTag data) implements CustomPacketPayload {
    public static final ResourceLocation CARPET_PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath("carpet", "hello");
    public static final CustomPacketPayload.Type<CarpetPayload> ID = new CustomPacketPayload.Type<>(CARPET_PAYLOAD_ID);
    public static final StreamCodec<FriendlyByteBuf, CarpetPayload> CODEC = CustomPacketPayload.codec(CarpetPayload::write, CarpetPayload::new);

    public CarpetPayload(FriendlyByteBuf input) {
        this(input.readNbt());
    }

    public void write(FriendlyByteBuf output) {
        output.writeNbt(data);
    }

    @Override public @NotNull Type<CarpetPayload> type() {
        return ID;
    }
}
