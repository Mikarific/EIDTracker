package com.mikarific.eidtracker.utils;

import com.mikarific.eidtracker.mixins.accessors.EntityAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

public class TrackerManager {
    private static final Map<ServerPlayer, Integer> trackerIds = new HashMap<>();
    private static final Map<ServerPlayer, Integer> trackerTicks = new HashMap<>();
    private static final Map<ServerPlayer, Double> trackerRates = new HashMap<>();

    public static void addTracker(ServerPlayer player) {
        trackerIds.put(player, null);
        trackerTicks.put(player, null);
        trackerRates.put(player, 0.0);
    }

    public static void removeTracker(ServerPlayer player, int tickCount) {
        sendRate(player, tickCount);
        trackerIds.remove(player);
        trackerTicks.remove(player);
        trackerRates.remove(player);
    }

    public static boolean isTracking(ServerPlayer player) {
        return trackerIds.containsKey(player);
    }

    public static void updateTracker(int tickCount) {
        int currentEntityId = EntityAccessor.eidtracker$getEntityCounter().get();
        for (ServerPlayer player : trackerIds.keySet()) {
            Integer trackerId = trackerIds.get(player);
            Integer trackerTick = trackerTicks.get(player);

            if (trackerId == null) {
                trackerIds.replace(player, currentEntityId);
                trackerId = currentEntityId;
            }
            if (trackerTick == null) {
                trackerTicks.replace(player, tickCount);
                trackerTick = tickCount;
            }

            int deltaId = currentEntityId - trackerId;
            int deltaTicks = tickCount - trackerTick;
            double rate = deltaTicks > 0 ? deltaId / (double) deltaTicks : 0.0;
            trackerRates.replace(player, rate);

            // 2^32 / 2^10 = 4194304
            if (currentEntityId >= trackerId + 4194304) {
                player.sendSystemMessage(Translation.tr(player, "eidtracker.commands.eid.track.finished", Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true)));
                removeTracker(player, tickCount);
            }
        }
    }

    public static void sendRate(ServerPlayer player, int tickCount) {
        int currentEntityId = EntityAccessor.eidtracker$getEntityCounter().get();
        int trackerId = trackerIds.get(player) != null ? trackerIds.get(player) : currentEntityId;
        int trackerTick = trackerTicks.get(player) != null ? trackerTicks.get(player) : tickCount;

        double time = (tickCount - trackerTick) / 1200.0;
        int total = currentEntityId - trackerId;
        double rate = trackerRates.get(player);

        long ticks = rate > 0 ? Math.round((long) (4294967296L / rate)) : Long.MAX_VALUE;

        int hours = (int) Math.floor(ticks / 72000.0);
        int minutes = (int) Math.floor((ticks / 1200.0) % 60);
        double seconds = (ticks / 20.0) % 20;

        Component displayTime = Component.literal(String.format("%.2f", time)).withStyle(ChatFormatting.BOLD);
        Component displayTotal = Component.literal(String.valueOf(total)).withStyle(ChatFormatting.BOLD);
        Component displayRate = Component.literal(String.format("%.1f", rate)).withStyle(ChatFormatting.BOLD);
        Component displayTicks = ticks != Long.MAX_VALUE ? Component.literal(String.valueOf(ticks)).withStyle(ChatFormatting.BOLD) : Component.literal("∞").withStyle(ChatFormatting.BOLD);
        Component displayHours = ticks != Long.MAX_VALUE ? Component.literal(String.valueOf(hours)).withStyle(ChatFormatting.BOLD) : Component.literal("∞").withStyle(ChatFormatting.BOLD);
        Component displayMinutes = ticks != Long.MAX_VALUE ? Component.literal(String.valueOf(minutes)).withStyle(ChatFormatting.BOLD) : Component.literal("∞").withStyle(ChatFormatting.BOLD);
        Component displaySeconds = ticks != Long.MAX_VALUE ? Component.literal(String.format("%.2f", seconds)).withStyle(ChatFormatting.BOLD) : Component.literal("∞").withStyle(ChatFormatting.BOLD);

        player.sendSystemMessage(Translation.tr(player, "eidtracker.commands.eid.track", displayTime, displayTotal, displayRate, displayTicks, displayHours, displayMinutes, displaySeconds));
    }
}