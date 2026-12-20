package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.model.Recipe;
import java.util.List;

/** Converts recipes to JSON text and back. */
public final class RecipeJsonMapper {

    private RecipeJsonMapper() {
    }

    /**
     * Converts recipes to JSON text.
     *
     * @param recipes the recipes to save
     * @return JSON text
     */
    public static String toJson(List<Recipe> recipes) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Reads recipes from JSON text.
     *
     * @param json JSON text produced by toJson
     * @return the recipes
     */
    public static List<Recipe> fromJson(String json) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}