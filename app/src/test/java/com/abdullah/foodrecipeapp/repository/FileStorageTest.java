package com.abdullah.foodrecipeapp.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.exception.StorageException;
import com.abdullah.foodrecipeapp.model.Administrator;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class FileStorageTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private FileStorage storage;

    private Recipe recipe(int id, String title) {
        return new RecipeBuilder(id, 10).title(title).servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
    }

    @Before
    public void setUp() {
        storage = new FileStorage(tmp.getRoot());
    }

    @Test
    public void saveRecipes_thenLoad_returnsTheSameRecipes() {
        storage.saveRecipes(Arrays.asList(recipe(1, "Pancakes"), recipe(2, "Omelette")));
        List<Recipe> loaded = storage.loadRecipes();
        assertEquals(2, loaded.size());
        assertEquals("Pancakes", loaded.get(0).getTitle());
        assertEquals("Omelette", loaded.get(1).getTitle());
    }

    @Test
    public void loadRecipes_noFileYet_returnsEmptyList() {
        assertTrue(storage.loadRecipes().isEmpty());
    }

    @Test
    public void saveRecipes_twice_keepsOnlyTheLatestData() {
        storage.saveRecipes(Arrays.asList(recipe(1, "Old"), recipe(2, "Older")));
        storage.saveRecipes(Collections.singletonList(recipe(3, "New")));
        List<Recipe> loaded = storage.loadRecipes();
        assertEquals(1, loaded.size());
        assertEquals("New", loaded.get(0).getTitle());
    }

    @Test
    public void saveRecipes_leavesNoTemporaryFileBehind() {
        storage.saveRecipes(Collections.singletonList(recipe(1, "Pancakes")));
        assertTrue(new File(tmp.getRoot(), FileStorage.RECIPES_FILE).exists());
        assertFalse(new File(tmp.getRoot(), FileStorage.RECIPES_FILE + ".tmp").exists());
    }

    @Test
    public void saveRecipes_missingFolder_createsIt() {
        File folder = new File(tmp.getRoot(), "a/b");
        new FileStorage(folder).saveRecipes(Collections.singletonList(recipe(1, "Pancakes")));
        assertTrue(new File(folder, FileStorage.RECIPES_FILE).exists());
    }

    @Test
    public void loadRecipes_damagedFile_throwsStorageException() throws IOException {
        Files.write(new File(tmp.getRoot(), FileStorage.RECIPES_FILE).toPath(),
                "garbage".getBytes());
        assertThrows(StorageException.class, () -> storage.loadRecipes());
    }

    @Test
    public void saveUsers_thenLoad_keepsRoles() {
        List<User> users = Arrays.asList(
                new RegisteredUser(1, "Ali", "ali@mail.com", "h1"),
                new Administrator(2, "Sara", "sara@mail.com", "h2"));
        storage.saveUsers(users);
        List<User> loaded = storage.loadUsers();
        assertEquals(2, loaded.size());
        assertEquals("REGISTERED_USER", loaded.get(0).getRole());
        assertEquals("ADMINISTRATOR", loaded.get(1).getRole());
    }

    @Test
    public void constructor_nullFolder_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new FileStorage(null));
    }
}
