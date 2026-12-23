package com.abdullah.foodrecipeapp.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import com.abdullah.foodrecipeapp.exception.StorageException;
import com.abdullah.foodrecipeapp.model.Administrator;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class UserJsonMapperTest {

    private List<User> roundTrip() {
        RegisteredUser ali = new RegisteredUser(1, "Ali", "ali@mail.com", "hash1");
        ali.setDietaryPreference("vegetarian");
        Administrator admin = new Administrator(2, "Sara", "sara@mail.com", "hash2");
        List<User> users = Arrays.asList(ali, admin);
        return UserJsonMapper.fromJson(UserJsonMapper.toJson(users));
    }

    @Test
    public void roundTrip_createsCorrectSubclasses() {
        List<User> loaded = roundTrip();
        assertEquals(2, loaded.size());
        assertTrue(loaded.get(0) instanceof RegisteredUser);
        assertTrue(loaded.get(1) instanceof Administrator);
    }

    @Test
    public void roundTrip_keepsBasicFields() {
        User ali = roundTrip().get(0);
        assertEquals(1, ali.getUserId());
        assertEquals("Ali", ali.getName());
        assertEquals("ali@mail.com", ali.getEmail());
        assertEquals("hash1", ali.getPasswordHash());
    }
    @Test
    public void roundTrip_keepsFavorites() {
        RegisteredUser ali = new RegisteredUser(1, "Ali", "ali@mail.com", "h");
        ali.addFavorite(7);
        ali.addFavorite(3);
        List<User> loaded = UserJsonMapper.fromJson(
                UserJsonMapper.toJson(Arrays.<User>asList(ali)));
        RegisteredUser loadedAli = (RegisteredUser) loaded.get(0);
        assertTrue(loadedAli.isFavorite(7));
        assertTrue(loadedAli.isFavorite(3));
        assertEquals(2, loadedAli.getFavoriteRecipeIds().size());
    }

    @Test
    public void fromJson_noFavoritesField_givesNoFavorites() {
        String json = "[{\"id\":1,\"role\":\"REGISTERED_USER\",\"name\":\"Z\","
                + "\"email\":\"z@mail.com\",\"passwordHash\":\"h\"}]";
        RegisteredUser user = (RegisteredUser) UserJsonMapper.fromJson(json).get(0);
        assertTrue(user.getFavoriteRecipeIds().isEmpty());
    }

    @Test
    public void roundTrip_keepsDietaryPreference() {
        RegisteredUser ali = (RegisteredUser) roundTrip().get(0);
        assertEquals("vegetarian", ali.getDietaryPreference());
    }

    @Test
    public void fromJson_unknownRole_throwsStorageException() {
        String json = "[{\"id\":1,\"role\":\"CHEF\",\"name\":\"Z\","
                + "\"email\":\"z@mail.com\",\"passwordHash\":\"h\"}]";
        assertThrows(StorageException.class, () -> UserJsonMapper.fromJson(json));
    }

    @Test
    public void fromJson_missingEmail_throwsStorageException() {
        String json = "[{\"id\":1,\"role\":\"REGISTERED_USER\",\"name\":\"Z\","
                + "\"passwordHash\":\"h\"}]";
        assertThrows(StorageException.class, () -> UserJsonMapper.fromJson(json));
    }

    @Test
    public void fromJson_notAList_throwsStorageException() {
        assertThrows(StorageException.class, () -> UserJsonMapper.fromJson("{}"));
    }

    @Test
    public void fromJson_notJson_throwsStorageException() {
        assertThrows(StorageException.class, () -> UserJsonMapper.fromJson("not json"));
    }
}