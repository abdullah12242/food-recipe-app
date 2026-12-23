package com.abdullah.foodrecipeapp.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** The fixed list of recipe categories. */
public final class Categories {

    /** Id that means "no category". */
    public static final int NONE = 0;
    /** Name shown for recipes without a category. */
    public static final String UNCATEGORIZED = "Uncategorized";

    private static final List<Category> ALL = Collections.unmodifiableList(Arrays.asList(
            new Category(1, "Breakfast"),
            new Category(2, "Lunch"),
            new Category(3, "Dinner"),
            new Category(4, "Dessert"),
            new Category(5, "Snacks"),
            new Category(6, "Drinks")));

    private Categories() {
    }

    /** @return all categories, in the order they are shown (read-only) */
    public static List<Category> all() {
        return ALL;
    }

    /**
     * Returns the name of a category.
     *
     * @param categoryId the category id
     * @return the name, or "Uncategorized" for 0 and unknown ids
     */
    public static String nameOf(int categoryId) {
        for (Category category : ALL) {
            if (category.getCategoryId() == categoryId) {
                return category.getName();
            }
        }
        return UNCATEGORIZED;
    }

    /**
     * Tells whether a category id belongs to a listed category.
     *
     * @param categoryId the category id
     * @return true for 1 to 6, false for everything else
     */
    public static boolean exists(int categoryId) {
        return !UNCATEGORIZED.equals(nameOf(categoryId));
    }
}