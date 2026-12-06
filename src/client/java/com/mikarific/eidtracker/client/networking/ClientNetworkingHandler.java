package com.mikarific.eidtracker.client.networking;

import com.mikarific.eidtracker.EIDTracker;
import com.mikarific.eidtracker.client.networking.carpet.CarpetPayload;
import com.mikarific.eidtracker.client.utils.ClientCounterManager;
import com.mikarific.eidtracker.networking.packets.CounterPayload;
import com.mikarific.eidtracker.networking.packets.HelloPayload;
import com.mikarific.eidtracker.networking.packets.SubscribePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;

public class ClientNetworkingHandler {
    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(HelloPayload.ID, (payload, context) -> {
            context.responseSender().sendPacket(new HelloPayload(EIDTracker.VERSION));
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientCounterManager.source = ClientCounterManager.CounterSource.ESTIMATE;
            ClientCounterManager.currentEntityId = null;
        });

        ClientPlayNetworking.registerGlobalReceiver(CounterPayload.ID, (payload, context) -> {
            ClientCounterManager.source = ClientCounterManager.CounterSource.EIDTRACKER;
            ClientCounterManager.currentEntityId = payload.currentEntityId();
        });

        ClientPlayNetworking.registerGlobalReceiver(SubscribePayload.ID, (payload, context) -> {
            if (!payload.subscription()) ClientCounterManager.source = ClientCounterManager.CounterSource.ESTIMATE;
            if (payload.subscription()) ClientCounterManager.source = ClientCounterManager.CounterSource.EIDTRACKER;
        });

        // Carpet
        PayloadTypeRegistry.playS2C().register(CarpetPayload.ID, CarpetPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(CarpetPayload.ID, (payload, context) -> {
            context.responseSender().sendPacket(new ServerboundCommandSuggestionPacket(Integer.MIN_VALUE, "/log "));
        });
    }
}
