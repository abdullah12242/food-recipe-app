package com.abdullah.foodrecipeapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AppContainerTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private AppContainer container;

    private AppContainer open() {
        AppContainer app = new AppContainer(tmp.getRoot(), 1000);
        app.start();
        return app;
    }

    private Recipe recipe(int id, int authorId) {
        return new RecipeBuilder(id, authorId)
                .title("Recipe " + id)
                .servings(2)
                .addIngredient("Flour", 100, "g")
                .addStep("Mix", 0)
                .build();
    }

    private void clearRecipes() {
        RecipeRepository.getInstance().getAll().forEach(r -> RecipeRepository.getInstance().remove(r.getRecipeId()));
    }

    @Before
    public void setUp() {
        clearRecipes();
        container = open();
    }

    @After
    public void tearDown() {
        if (container != null) {
            container.shutdown();
        }
        clearRecipes();
    }

    @Test
    public void container_createsControllersAndServices() {
        assertNotNull(container.getAuth());
        assertNotNull(container.getRecipes());
        assertNotNull(container.getAdmin());
        assertNotNull(container.getReviews());
        assertNotNull(container.getFavorites());
        assertNotNull(container.getSession());
        assertNotNull(container.getUserRepository());
        assertNotNull(container.getRecipeRepository());
        assertNotNull(container.getPushClient());
    }

    @Test
    public void favorite_survivesRestart() {
        AppContainer first = open();
        first.getAuth().register("Ali", "ali@mail.com", "secret1");
        Recipe published = recipe(9, 3);
        published.submit();
        published.approve();
        first.getRecipeRepository().add(published);
        User ali = first.getAuth().login("ali@mail.com", "secret1");
        first.getFavorites().toggleFavorite(ali, 9);
        first.shutdown();
        clearRecipes();
        container = open();
        User again = container.getAuth().login("ali@mail.com", "secret1");
        assertEquals(1, container.getFavorites().getFavorites(again).size());
    }

    @Test
    public void session_isAdmin_returnsTrueOnlyForAdminUser() {
        AppContainer app = open();
        assertFalse(app.getSession().isAdmin());

        User regUser = app.getAuth().register("Normal", "normal@mail.com", "pass123");
        app.getSession().login(regUser);
        assertFalse(app.getSession().isAdmin());

        User adminUser = new com.abdullah.foodrecipeapp.model.Administrator(2, "Admin", "admin@mail.com", "pass123");
        app.getSession().login(adminUser);
        assertTrue(app.getSession().isAdmin());

        app.getSession().logout();
        assertFalse(app.getSession().isAdmin());
        app.shutdown();
    }
}
