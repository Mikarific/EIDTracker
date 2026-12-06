package com.mikarific.eidtracker.utils;

import com.mikarific.eidtracker.mixins.accessors.TranslatableContentsAccessor;
import com.mikarific.eidtracker.networking.ServerNetworkingHandler;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.TranslatableFormatException;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class Translation {
    public static Component tr(ServerPlayer player, String string) {
        return tr(player, string, Style.EMPTY, TranslatableContents.NO_ARGS);
    }

    public static Component tr(ServerPlayer player, String string, Object... objects) {
        return tr(player, string, Style.EMPTY, objects);
    }

    public static Component tr(ServerPlayer player, String string, Style style, Object... objects) {
        if (ServerNetworkingHandler.hasClientMod(player.getUUID())) {
            return Component.translatable(string, objects).withStyle(style);
        } else {
            return fallback(string, style, objects);
        }
    }

    private static Component fallback(String key, Style style, Object... args) {
        TranslatableContentsAccessor contents = (TranslatableContentsAccessor) Component.translatable(key, args).getContents();
        String pattern = Language.getInstance().getOrDefault(key);

        try {
            List<FormattedText> segments = new ArrayList<>();
            contents.eidtracker$invokeDecomposeTemplate(pattern, segments::add);

            MutableComponent result = Component.empty();
            for (FormattedText segment : segments) {
                if (segment instanceof Component component) {
                    result.append(component);
                } else {
                    result.append(Component.literal(segment.getString()).withStyle(style));
                }
            }
            return result;
        } catch (TranslatableFormatException e) {
            return Component.literal(pattern);
        }
    }
}
