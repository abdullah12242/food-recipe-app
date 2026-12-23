package com.abdullah.foodrecipeapp.repository;

import static com.abdullah.foodrecipeapp.repository.JsonFields.optional;
import static com.abdullah.foodrecipeapp.repository.JsonFields.require;

import com.abdullah.foodrecipeapp.exception.StorageException;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.model.UserFactory;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

/** Converts users to JSON text and back. */
public final class UserJsonMapper {

    private UserJsonMapper() {
    }

    /**
     * Converts users to JSON text. Only password hashes are saved, never passwords.
     *
     * @param users the users to save
     * @return JSON text
     */
    public static String toJson(List<User> users) {
        JsonArray array = new JsonArray();
        for (User user : users) {
            JsonObject o = new JsonObject();
            o.addProperty("id", user.getUserId());
            o.addProperty("role", user.getRole());
            o.addProperty("name", user.getName());
            o.addProperty("email", user.getEmail());
            o.addProperty("passwordHash", user.getPasswordHash());
            if (user instanceof RegisteredUser) {
                RegisteredUser registered = (RegisteredUser) user;
                o.addProperty("dietaryPreference", registered.getDietaryPreference());
                JsonArray favorites = new JsonArray();
                for (int recipeId : registered.getFavoriteRecipeIds()) {
                    favorites.add(recipeId);
                }
                o.add("favorites", favorites);
            }
            array.add(o);
        }
        return new GsonBuilder().setPrettyPrinting().create().toJson(array);
    }

    /**
     * Reads users from JSON text. UserFactory creates the right subclass.
     *
     * @param json JSON text produced by toJson
     * @return the users
     * @throws StorageException if the text is not valid user data
     */
    public static List<User> fromJson(String json) {
        try {
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonArray()) {
                throw new StorageException("User data must be a JSON list");
            }
            List<User> users = new ArrayList<>();
            for (JsonElement element : root.getAsJsonArray()) {
                users.add(toUser(element.getAsJsonObject()));
            }
            return users;
        } catch (StorageException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new StorageException("User data is invalid: " + e.getMessage(), e);
        }
    }

    private static User toUser(JsonObject o) {
        User user = UserFactory.create(
                require(o, "role").getAsString(),
                require(o, "id").getAsInt(),
                require(o, "name").getAsString(),
                require(o, "email").getAsString(),
                require(o, "passwordHash").getAsString());
        if (user instanceof RegisteredUser) {
            RegisteredUser registered = (RegisteredUser) user;
            registered.setDietaryPreference(optional(o, "dietaryPreference"));
            JsonElement favorites = o.get("favorites");
            if (favorites != null && favorites.isJsonArray()) {
                for (JsonElement recipeId : favorites.getAsJsonArray()) {
                    registered.addFavorite(recipeId.getAsInt());
                }
            }
        }
        return user;
    }
}