package com.abdullah.foodrecipeapp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class ReviewTest {

    @Test
    public void constructor_oneStar_isAccepted() {
        assertEquals(1, new Review(1, 1, "ok").getStars());
    }

    @Test
    public void constructor_fiveStars_isAccepted() {
        assertEquals(5, new Review(1, 5, "great").getStars());
    }

    @Test
    public void constructor_zeroStars_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 0, "bad"));
    }

    @Test
    public void constructor_sixStars_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Review(1, 6, "too much"));
    }

    @Test
    public void constructor_negativeStars_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Review(1, -3, "bad"));
    }
}
