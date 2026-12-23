package com.abdullah.foodrecipeapp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import org.junit.Before;
import org.junit.Test;

public class RegisteredUserTest {

    private RegisteredUser user;

    @Before
    public void setUp() {
        user = new RegisteredUser(1, "Ali", "ali@mail.com", "h");
    }

    @Test
    public void getRole_returnsRegisteredUser() {
        assertEquals("REGISTERED_USER", user.getRole());
    }

    @Test
    public void getDietaryPreference_newUser_isEmpty() {
        assertEquals("", user.getDietaryPreference());
    }

    @Test
    public void addFavorite_newId_returnsTrue() {
        assertTrue(user.addFavorite(5));
    }

    @Test
    public void addFavorite_sameIdTwice_returnsFalse() {
        user.addFavorite(5);
        assertFalse(user.addFavorite(5));
    }

    @Test
    public void removeFavorite_existingId_returnsTrue() {
        user.addFavorite(5);
        assertTrue(user.removeFavorite(5));
        assertFalse(user.isFavorite(5));
    }

    @Test
    public void removeFavorite_unknownId_returnsFalse() {
        assertFalse(user.removeFavorite(5));
    }

    @Test
    public void isFavorite_afterAdd_returnsTrue() {
        user.addFavorite(5);
        assertTrue(user.isFavorite(5));
        assertFalse(user.isFavorite(6));
    }

    @Test
    public void getFavoriteRecipeIds_returnsSortedCopy() {
        user.addFavorite(5);
        user.addFavorite(2);
        user.addFavorite(9);
        assertEquals(Arrays.asList(2, 5, 9), new ArrayList<>(user.getFavoriteRecipeIds()));
        user.getFavoriteRecipeIds().clear();
        assertEquals(3, user.getFavoriteRecipeIds().size());
    }
}