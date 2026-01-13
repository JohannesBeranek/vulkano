package org.jber.util;

import java.util.concurrent.TimeUnit;

/**
 * Utility class for time-related operations, specifically for high-resolution timing.
 */
public final class TimeUtil {
    private TimeUtil() {
        // Prevent instantiation
    }

    /**
     * Formats nanoseconds into a human-readable string (e.g., "1.23 ms", "450 ns").
     *
     * @param nanos The time in nanoseconds.
     * @return A formatted string.
     */
    public static String formatNanos(long nanos) {
        if (nanos < 1000) {
            return nanos + " ns";
        } else if (nanos < 1_000_000) {
            return String.format("%.2f µs", nanos / 1000.0);
        } else if (nanos < 1_000_000_000) {
            return String.format("%.2f ms", nanos / 1_000_000.0);
        } else {
            return String.format("%.2f s", nanos / 1_000_000_000.0);
        }
    }
}
