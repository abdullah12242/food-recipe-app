package com.abdullah.foodrecipeapp.model;

/** A recipe category such as "Dessert". */
public class Category {

    private final int categoryId;
    private final String name;

    /**
     * Creates a category.
     *
     * @param categoryId unique id
     * @param name       category name
     */
    public Category(int categoryId, String name) {
        this.categoryId = categoryId;
        this.name = name;
    }

    /** @return the category id */
    public int getCategoryId() {
        return categoryId;
    }

    /** @return the category name */
    public String getName() {
        return name;
    }
}
