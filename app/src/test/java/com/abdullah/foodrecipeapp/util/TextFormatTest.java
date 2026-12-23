package com.abdullah.foodrecipeapp.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class TextFormatTest {

    @Test
    public void quantity_wholeNumber_hasNoDecimals() {
        assertEquals("100", TextFormat.quantity(100.0));
    }

    @Test
    public void quantity_oneDecimal_keepsOneDecimal() {
        assertEquals("1.5", TextFormat.quantity(1.5));
    }

    @Test
    public void quantity_twoDecimals_keepsTwoDecimals() {
        assertEquals("2.25", TextFormat.quantity(2.25));
    }

    @Test
    public void quantity_manyDecimals_roundsToTwo() {
        assertEquals("0.33", TextFormat.quantity(0.333));
    }

    @Test
    public void quantity_almostWhole_roundsUpToWhole() {
        assertEquals("4", TextFormat.quantity(3.999));
    }

    @Test
    public void quantity_negative_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> TextFormat.quantity(-1));
    }

    @Test
    public void duration_zero_returnsNoTimer() {
        assertEquals("No timer", TextFormat.duration(0));
    }

    @Test
    public void duration_underOneMinute_returnsSeconds() {
        assertEquals("30 sec", TextFormat.duration(30));
    }

    @Test
    public void duration_fullMinutes_returnsMinutes() {
        assertEquals("1 min", TextFormat.duration(60));
    }

    @Test
    public void duration_minutesAndSeconds_returnsBoth() {
        assertEquals("2 min 5 sec", TextFormat.duration(125));
    }

    @Test
    public void duration_oneHour_returnsSixtyMinutes() {
        assertEquals("60 min", TextFormat.duration(3600));
    }

    @Test
    public void duration_negative_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> TextFormat.duration(-5));
    }
}