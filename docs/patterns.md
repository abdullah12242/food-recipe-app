# Design Patterns

| Pattern | Category | Classes involved | Problem it solves |
|---|---|---|---|
| Factory | Creational | UserFactory, User, RegisteredUser, Administrator | Creates the right User subclass from a role name in one place, so the loading code needs no if-else chain and a new role is added in one class. |
| Builder | Creational | RecipeBuilder, Recipe, Ingredient, RecipeStep | A recipe is entered piece by piece (title, servings, many ingredients and steps). The builder collects the parts, numbers the steps and checks completeness in build(), so an incomplete recipe never exists. |