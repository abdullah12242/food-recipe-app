package com.abdullah.foodrecipeapp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.exception.StorageException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.FileStorage;
import java.io.File;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AutoSaveServiceTest {

    /** Storage that fails a given number of times, like a full disk that recovers. */
    private static class FlakyStorage extends FileStorage {
        private final AtomicInteger failuresLeft;

        FlakyStorage(File directory, int failures) {
            super(directory);
            this.failuresLeft = new AtomicInteger(failures);
        }

        @Override
        public synchronized void saveRecipes(List<Recipe> recipes) {
            if (failuresLeft.getAndDecrement() > 0) {
                throw new StorageException("disk full");
            }
            super.saveRecipes(recipes);
        }
    }

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private FileStorage storage;
    private List<Recipe> recipeList;
    private List<User> userList;
    private AutoSaveService service;

    private Recipe recipe(int id) {
        return new RecipeBuilder(id, 10).title("Recipe " + id).servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
    }

    private static boolean waitUntil(BooleanSupplier condition) throws InterruptedException {
        long end = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < end) {
            if (condition.getAsBoolean()) {
                return true;
            }
            Thread.sleep(20);
        }
        return condition.getAsBoolean();
    }

    @Before
    public void setUp() {
        storage = new FileStorage(tmp.getRoot());
        recipeList = new CopyOnWriteArrayList<>();
        userList = new CopyOnWriteArrayList<>();
        service = new AutoSaveService(storage, () -> recipeList, () -> userList, 50);
    }

    @After
    public void tearDown() {
        service.stop();
    }

    @Test
    public void constructor_nullStorage_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new AutoSaveService(null, () -> recipeList, () -> userList, 50));
    }

    @Test
    public void constructor_nullRecipeSupplier_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new AutoSaveService(storage, null, () -> userList, 50));
    }

    @Test
    public void constructor_nullUserSupplier_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new AutoSaveService(storage, () -> recipeList, null, 50));
    }

    @Test
    public void constructor_zeroInterval_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new AutoSaveService(storage, () -> recipeList, () -> userList, 0));
    }

    @Test
    public void isRunning_beforeStart_returnsFalse() {
        assertFalse(service.isRunning());
    }

    @Test
    public void saveNow_notDirty_writesNothingAndReturnsTrue() {
        assertTrue(service.saveNow());
        assertFalse(new File(tmp.getRoot(), "recipes.json").exists());
    }

    @Test
    public void saveNow_afterMarkDirty_writesRecipesAndUsers() {
        recipeList.add(recipe(1));
        userList.add(new RegisteredUser(1, "Ali", "ali@mail.com", "h"));
        service.markDirty();
        assertTrue(service.saveNow());
        assertEquals(1, storage.loadRecipes().size());
        assertEquals(1, storage.loadUsers().size());
    }

    @Test
    public void saveNow_afterSaving_clearsDirtyFlag() {
        service.markDirty();
        service.saveNow();
        assertFalse(service.isDirty());
    }

    @Test
    public void onRecipesChanged_marksDirty() {
        assertFalse(service.isDirty());
        service.onRecipesChanged();
        assertTrue(service.isDirty());
    }

    @Test
    public void saveNow_storageFails_returnsFalseAndKeepsDirty() {
        FlakyStorage flaky = new FlakyStorage(tmp.getRoot(), 1);
        service = new AutoSaveService(flaky, () -> recipeList, () -> userList, 50);
        recipeList.add(recipe(1));
        service.markDirty();
        assertFalse(service.saveNow());
        assertTrue(service.isDirty());
    }

    @Test
    public void saveNow_afterFailure_nextCallSucceeds() {
        FlakyStorage flaky = new FlakyStorage(tmp.getRoot(), 1);
        service = new AutoSaveService(flaky, () -> recipeList, () -> userList, 50);
        recipeList.add(recipe(1));
        service.markDirty();
        service.saveNow();
        assertTrue(service.saveNow());
        assertEquals(1, flaky.loadRecipes().size());
    }

    @Test
    public void start_twice_throwsIllegalStateException() {
        service.start();
        assertThrows(IllegalStateException.class, () -> service.start());
    }

    @Test
    public void start_changesMadeLater_areSavedInBackground() throws InterruptedException {
        service.start();
        recipeList.add(recipe(1));
        service.markDirty();
        assertTrue(waitUntil(() -> storage.loadRecipes().size() == 1));
    }

    @Test
    public void start_storageFailsTwice_taskKeepsRunningAndSavesLater()
            throws InterruptedException {
        FlakyStorage flaky = new FlakyStorage(tmp.getRoot(), 2);
        service = new AutoSaveService(flaky, () -> recipeList, () -> userList, 50);
        recipeList.add(recipe(1));
        service.markDirty();
        service.start();
        assertTrue(waitUntil(() -> flaky.loadRecipes().size() == 1));
    }

    @Test
    public void stop_unsavedChanges_savesThem() {
        recipeList.add(recipe(1));
        service.markDirty();
        service.stop();
        assertEquals(1, storage.loadRecipes().size());
    }

    @Test
    public void stop_afterStart_stopsRunning() {
        service.start();
        assertTrue(service.isRunning());
        service.stop();
        assertFalse(service.isRunning());
    }

    @Test
    public void stop_withoutStart_doesNotThrow() {
        service.stop();
        assertFalse(service.isRunning());
    }

    @Test
    public void start_afterStop_isAllowed() {
        service.start();
        service.stop();
        service.start();
        assertTrue(service.isRunning());
    }
}
