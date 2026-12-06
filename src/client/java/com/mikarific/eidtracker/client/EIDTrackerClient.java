package com.mikarific.eidtracker.client;

import com.mikarific.eidtracker.client.networking.ClientNetworkingHandler;
import net.fabricmc.api.ClientModInitializer;

public class EIDTrackerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientNetworkingHandler.init();
    }
}