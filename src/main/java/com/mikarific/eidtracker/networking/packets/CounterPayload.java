package com.mikarific.eidtracker.networking.packets;

import com.mikarific.eidtracker.EIDTracker;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record CounterPayload(int currentEntityId) implements CustomPacketPayload {
    public static final ResourceLocation COUNTER_PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath(EIDTracker.MOD_ID, "counter");
    public static final CustomPacketPayload.Type<CounterPayload> ID = new CustomPacketPayload.Type<>(COUNTER_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, CounterPayload> CODEC = StreamCodec.composite(ByteBufCodecs.INT, CounterPayload::currentEntityId, CounterPayload::new);

    @Override public @NotNull Type<CounterPayload> type() {
        return ID;
    }
}
