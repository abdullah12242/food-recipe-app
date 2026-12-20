# Concurrency

## The concurrent feature: background autosave
`AutoSaveService` runs one background thread (a daemon thread named "autosave", created by a
`ScheduledExecutorService`). Every 30 seconds it checks a dirty flag and, if the data changed,
saves recipes and users to JSON files through `FileStorage`. When the app is stopped, `stop()`
shuts the thread down and saves one last time, so no change is lost.

## Which data is shared
| Shared data | Used by | How it is protected |
|---|---|---|
| RecipeRepository.recipes | UI thread (add, approve) and autosave thread (read) | ConcurrentHashMap; getAll() returns a copy |
| RecipeRepository listeners | UI thread, controllers | CopyOnWriteArrayList (safe to iterate while a screen registers) |
| Recipe (lists, status, reason, category) | UI thread writes, autosave thread reads | Lists are CopyOnWriteArrayList; fields are volatile; every method that changes a recipe is synchronized; the JSON mapper reads a recipe inside synchronized(recipe), so a saved recipe is one consistent snapshot |
| Dirty flag | UI thread sets, autosave thread clears | AtomicBoolean (getAndSet is one atomic step) |
| Data files | Autosave thread and stop() | FileStorage methods are synchronized, and AutoSaveService saves inside its own lock; files are written to a .tmp file first |
| Id counters | Several threads | AtomicInteger |

## Race conditions that were avoided
1. Check-then-act: addReview first checks "has this user reviewed?" and then adds. Without a lock two threads could both pass the check and create a duplicate review. addReview is synchronized, so check and add are one step. Test: 20 threads add a review for the same user, exactly one succeeds.
2. Iterating while changing: saving iterates over the reviews while another thread adds one. A plain ArrayList would throw ConcurrentModificationException. CopyOnWriteArrayList iterates over a snapshot. Test: saving in a loop while 8 threads add reviews.
3. Lost update of the dirty flag: a change that happens while saving must not be forgotten. The flag is cleared before saving (getAndSet(false)); if a new change arrives during the save, the flag becomes true again and the next run saves it. If a save fails, the flag is set back to true.
4. Dying scheduled task: an uncaught exception cancels all later runs of a scheduled task. saveNow() catches RuntimeException, logs it at SEVERE and returns false, so autosave keeps trying.

## Deadlock avoidance
Locks are always taken in the same order: controller lock, then recipe lock; the autosave thread takes the storage lock, then a recipe lock. No code holds a recipe lock and then asks for the storage lock, so a cycle (deadlock) is not possible. Notifying listeners (onRecipesChanged) only sets an AtomicBoolean and never blocks.

## Tests
RecipeConcurrencyTest (stress tests with 8 to 20 threads started at the same moment with a CountDownLatch) and AutoSaveServiceTest (background save, failing disk that recovers, start/stop).