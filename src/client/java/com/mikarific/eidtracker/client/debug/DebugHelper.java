package com.mikarific.eidtracker.client.debug;

import com.mikarific.eidtracker.client.utils.ClientCounterManager;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.Entity;

public class DebugHelper {
    public static String getEntityIDLine(boolean colored) {
        String prefix = "EID" + (ClientCounterManager.source == ClientCounterManager.CounterSource.ESTIMATE ? " [est]" : "");

        String value = String.valueOf(ClientCounterManager.currentEntityId);

        double overflowTo0Percent = ClientCounterManager.getPercentOfOverflow(ClientCounterManager.currentEntityId);
        String percentage = String.format("%.2f%%", overflowTo0Percent);

        double speedPerSec = ClientCounterManager.getIncrementSpeed();
        String incrementSpeed = String.format("%.0f/s", speedPerSec);

        if (colored) {
            ChatFormatting percentColor = overflowTo0Percent > 99.99 ? ChatFormatting.RED : (overflowTo0Percent > 99.9 ? ChatFormatting.YELLOW : ChatFormatting.GREEN);
            percentage = percentColor + percentage + ChatFormatting.RESET;

            double hours = speedPerSec > 0 ? (1L << 32) / (speedPerSec * 3600) : Double.POSITIVE_INFINITY;
            ChatFormatting incrementColor = hours < 12 ? ChatFormatting.GOLD : hours < 24 ? ChatFormatting.YELLOW : speedPerSec >= 1e-6 ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY;
            incrementSpeed = incrementColor + incrementSpeed + ChatFormatting.RESET;
        }

        return prefix + ": " + value + " / " + percentage + " / " + incrementSpeed;
    }

    public static String getLookingAtEntityIDLine(Entity entity) {
        return "EID: " + entity.getId();
    }
}
