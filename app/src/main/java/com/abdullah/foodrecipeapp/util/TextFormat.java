package com.abdullah.foodrecipeapp.util;

import java.util.Locale;

/** Turns numbers into short texts for the screens. */
public final class TextFormat {

    private static final int SECONDS_PER_MINUTE = 60;

    private TextFormat() {
    }

    /**
     * Formats an ingredient quantity: whole numbers without decimals, others with
     * at most two decimals (2.0 becomes "2", 1.5 becomes "1.5", 0.333 becomes "0.33").
     *
     * @param value the quantity, not negative
     * @return the text
     */
    public static String quantity(double value) {
        if (value < 0) {
            throw new IllegalArgumentException("Quantity must not be negative");
        }
        double rounded = Math.round(value * 100.0) / 100.0;
        if (rounded == Math.rint(rounded)) {
            return String.valueOf((long) rounded);
        }
        String text = String.format(Locale.US, "%.2f", rounded);
        return text.endsWith("0") ? text.substring(0, text.length() - 1) : text;
    }

    /**
     * Formats a timer, for example 90 becomes "1 min 30 sec".
     *
     * @param seconds the length, not negative
     * @return the text, "No timer" for 0
     */
    public static String duration(int seconds) {
        if (seconds < 0) {
            throw new IllegalArgumentException("Seconds must not be negative");
        }
        if (seconds == 0) {
            return "No timer";
        }
        int minutes = seconds / SECONDS_PER_MINUTE;
        int rest = seconds % SECONDS_PER_MINUTE;
        if (minutes == 0) {
            return rest + " sec";
        }
        return rest == 0 ? minutes + " min" : minutes + " min " + rest + " sec";
    }
}