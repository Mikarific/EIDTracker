package com.mikarific.eidtracker.utils;

import net.fabricmc.loader.api.FabricLoader;

public class TweakerooHelper {
    public static boolean isTweakerooInstalled() {
        return FabricLoader.getInstance().isModLoaded("tweakeroo");
    }

    public static boolean getTweak(String tweak) {
        if (!isTweakerooInstalled()) return false;

        try {
            Class<?> clazz = Class.forName("fi.dy.masa.tweakeroo.config.FeatureToggle");
            Object toggle = Enum.valueOf(clazz.asSubclass(Enum.class), tweak);
            return (boolean) clazz.getMethod("getBooleanValue").invoke(toggle);
        } catch (Exception e) {
            return false;
        }
    }
}
