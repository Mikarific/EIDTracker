package com.mikarific.eidtracker.networking;

import com.mikarific.eidtracker.EIDTracker;
import com.mikarific.eidtracker.networking.packets.CounterPayload;
import com.mikarific.eidtracker.networking.packets.HelloPayload;
import com.mikarific.eidtracker.networking.packets.SubscribePayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ServerNetworkingHandler {
    public static final Set<UUID> clients = ConcurrentHashMap.newKeySet();

    public static void init() {
        PayloadTypeRegistry.playS2C().register(HelloPayload.ID, HelloPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SubscribePayload.ID, SubscribePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CounterPayload.ID, CounterPayload.CODEC);

        PayloadTypeRegistry.playC2S().register(HelloPayload.ID, HelloPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SubscribePayload.ID, SubscribePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CounterPayload.ID, CounterPayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!server.isDedicatedServer()) {
                clients.add(handler.player.getUUID());
                return;
            }
            sender.sendPacket(new HelloPayload(EIDTracker.VERSION));
        });

        ServerPlayNetworking.registerGlobalReceiver(HelloPayload.ID, (payload, context) -> {
            clients.add(context.player().getUUID());
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            clients.remove(handler.player.getUUID());
        });
    }

    public static boolean hasClientMod(UUID uuid) {
        return clients.contains(uuid);
    }
}
