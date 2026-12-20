# Error Handling and Logging

## Custom exceptions
| Exception | Thrown when |
|---|---|
| InvalidRecipeException | A recipe has an empty title, servings <= 0, or no ingredients or steps |
| DuplicateReviewException | A user reviews the same recipe twice |
| StorageException | A data file cannot be read, written or contains invalid data |
| InvalidStateTransitionException | (added later) A recipe is moved to a status that is not allowed |

## Rules followed
- No catch block is empty: every catch either logs, rethrows, or converts the error.
- Low-level errors (IOException, JSON errors) are wrapped in StorageException with the original cause kept.
- Logging uses java.util.logging with levels: INFO (saved/loaded), WARNING (damaged file, failed listener), SEVERE (cannot read/write file).
- System.out.println is never used.