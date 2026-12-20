# Test Plan

## Partitions and boundaries
| Input | Valid partition | Invalid partition | Boundary values tested |
|---|---|---|---|
| Review stars | 1 to 5 | 0 or less, 6 or more | 0, 1, 5, 6, -3 |
| Servings (scaleServings) | n > 0 | n <= 0 | -1, 0, 1 |
| Password length | 6 or more | 0 to 5 | 5, 6 |
| E-mail | text@text.text | no @, no dot | ali@mail, alimail.com |
| Search query | text, empty, null | - | "", null, upper/lower case |
| Category filter | 0 (all) or an existing id | negative | -1, 0 |
| JSON data | valid list | not JSON, not a list, missing field, unknown status | "garbage", "{}" |

## Test-first evidence (test commit comes before the code commit)
1. scaleServings: "test: add failing tests for scaleServings" then "feat: implement scaleServings ..."
2. Review stars: "test: add failing tests for review star validation" then "feat: validate review stars ..."
3. UserFactory, RecipeBuilder, RecipeRepository (+observer), RecipeJsonMapper, UserJsonMapper, FileStorage, PasswordHasher, AuthController, RecipeController, ReviewController follow the same pattern.

## Black-box and white-box
- Black-box: tests written from the requirements (FR3 search, FR5 scaling, FR8 one review per recipe).
- White-box: tests for each branch (duplicate vs. new review, published vs. draft, missing vs. present JSON field).