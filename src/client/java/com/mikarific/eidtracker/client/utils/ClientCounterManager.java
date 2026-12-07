package com.mikarific.eidtracker.client.utils;

public class ClientCounterManager {
    public enum CounterSource {
        ESTIMATE,
        CARPETTIS,
        EIDTRACKER
    }

    public static CounterSource source = CounterSource.ESTIMATE;
    public static Integer currentEntityId = null;
    public static boolean entityIdLoggerExists = false;

    public static double getPercentOfOverflow(int value) {
        long distanceUntil0 = value > 0 ? ((1L << 32) - value) : -1L * value;
        return 100.0 * ((1L << 32) - distanceUntil0) / (1L << 32);
    }

    private static Integer previousEntityId = null;
    private static long previousUpdateTime = 0;
    private static double incrementSpeed = 0;

    public static double getIncrementSpeed() {
        long now = System.currentTimeMillis();

        if (currentEntityId == null) return 0;
        if (now - previousUpdateTime < 250) return incrementSpeed;

        if (previousEntityId != null && previousUpdateTime != 0) {
            long elapsed = now - previousUpdateTime;
            if (elapsed > 0) {
                double speed = (currentEntityId - (long) previousEntityId) * 1000.0 / elapsed;
                incrementSpeed += (speed - incrementSpeed) * 0.25;
            }
        } else {
            incrementSpeed = 0;
        }

        previousEntityId = currentEntityId;
        previousUpdateTime = now;

        return incrementSpeed;
    }
}
