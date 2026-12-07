package com.mikarific.eidtracker;

import com.mikarific.eidtracker.networking.ServerNetworkingHandler;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EIDTracker implements ModInitializer {
    public static final String MOD_ID = "eidtracker";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String VERSION = /*$ mod_version*/"2.0.1";
    public static final String MINECRAFT = /*$ minecraft*/"1.21.1";

    @Override
    public void onInitialize() {
        ServerNetworkingHandler.init();
    }
}
