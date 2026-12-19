package com.abdullah.foodrecipeapp.repository;

/** Observer interface: implemented by anything that wants to know when recipes change. */
public interface RecipeListener {

    /** Called after the set of recipes has changed. */
    void onRecipesChanged();
}
