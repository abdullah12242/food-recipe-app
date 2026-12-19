package com.abdullah.foodrecipeapp.model;

/** One ingredient line of a recipe, for example 200 g flour. */
public class Ingredient {

    private final String name;
    private final double quantity;
    private final String unit;

    /**
     * Creates an ingredient.
     *
     * @param name     ingredient name, not blank
     * @param quantity amount, greater than 0
     * @param unit     unit such as "g" or "cup"
     */
    public Ingredient(String name, double quantity, String unit) {
        // precondition
        if (name == null || name.trim().isEmpty() || quantity <= 0) {
            throw new IllegalArgumentException("Ingredient needs a name and a quantity > 0");
        }
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    /** @return the ingredient name */
    public String getName() {
        return name;
    }

    /** @return the quantity */
    public double getQuantity() {
        return quantity;
    }

    /** @return the unit */
    public String getUnit() {
        return unit;
    }

    /**
     * Returns a scaled copy of this ingredient.
     *
     * @param factor multiplication factor, greater than 0
     * @return a new ingredient with quantity multiplied by factor
     */
    public Ingredient getScaled(double factor) {
        // precondition
        if (factor <= 0) {
            throw new IllegalArgumentException("Factor must be > 0");
        }
        return new Ingredient(name, quantity * factor, unit);
    }
}