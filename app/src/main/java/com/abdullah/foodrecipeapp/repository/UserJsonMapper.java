package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.model.User;
import java.util.List;

/** Converts users to JSON text and back. */
public final class UserJsonMapper {

    private UserJsonMapper() {
    }

    /**
     * Converts users to JSON text.
     *
     * @param users the users to save
     * @return JSON text
     */
    public static String toJson(List<User> users) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Reads users from JSON text. UserFactory creates the right subclass.
     *
     * @param json JSON text produced by toJson
     * @return the users
     */
    public static List<User> fromJson(String json) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}