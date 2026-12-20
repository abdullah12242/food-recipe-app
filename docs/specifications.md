# Specifications (pre-conditions, post-conditions, invariants)

Pre-conditions are checked with `if` and an exception (always active).
Post-conditions and invariants are checked with `assert` (active in unit tests).

| Method | Pre-condition | Post-condition / Invariant |
|---|---|---|
| Recipe.scaleServings(n) | n > 0, else IllegalArgumentException | Result has the same number of ingredients as the recipe (assert) |
| Review constructor | 1 <= stars <= 5, else IllegalArgumentException | Invariant: stars stays between 1 and 5 (assert) |
| Recipe.addReview(r) | The user has not reviewed this recipe yet, else DuplicateReviewException | The list of reviews grew by exactly 1 (assert) |
| RecipeBuilder.build() | At least one ingredient and one step, else InvalidRecipeException | Recipe has the same ingredients and steps as the builder (assert) |
| RecipeRepository.add(r) | r is not null and its id is unused | The recipe can be found by its id (assert) |
| AuthController.register(...) | Name not blank, valid e-mail, password >= 6 characters, e-mail not used | The new user can be found by e-mail (assert) |
| PasswordHasher.hash(p) | p is not null or empty | Result has the form salt:hash || RecipeController.searchRecipes(q, c) | c >= 0, else IllegalArgumentException | Every returned recipe is PUBLISHED (assert) |
| RecipeController.getRecipe(id) | The recipe exists and is PUBLISHED, else RecipeNotFoundException | The returned recipe has the requested id |
| ReviewController.addReview(...) | Recipe is published; 1 <= stars <= 5; the user has not reviewed it yet | The review is stored and all listeners are notified |