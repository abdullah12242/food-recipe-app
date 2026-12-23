package com.abdullah.foodrecipeapp;

import com.abdullah.foodrecipeapp.controller.AdminController;
import com.abdullah.foodrecipeapp.controller.AuthController;
import com.abdullah.foodrecipeapp.controller.RecipeController;
import com.abdullah.foodrecipeapp.controller.ReviewController;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.model.UserFactory;
import com.abdullah.foodrecipeapp.controller.FavoritesController;
import com.abdullah.foodrecipeapp.repository.FileStorage;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import com.abdullah.foodrecipeapp.repository.UserRepository;
import com.abdullah.foodrecipeapp.service.AutoSaveService;
import com.abdullah.foodrecipeapp.service.InMemoryPushClient;
import com.abdullah.foodrecipeapp.service.NotificationService;
import com.abdullah.foodrecipeapp.service.PushNotificationAdapter;
import java.io.File;
import java.util.Optional;

/**
 * Dependency injection container for the app. It builds all repositories,
 * services and controllers and wires them together.
 */
public class AppContainer {

    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;
    private final FileStorage storage;
    private final FavoritesController favorites;
    private final AutoSaveService autoSave;
    private final AuthController auth;
    private final RecipeController recipes;
    private final AdminController admin;
    private final ReviewController reviews;
    private final Session session;
    private final InMemoryPushClient pushClient;

    public AppContainer(File filesDir, long autoSaveIntervalMillis) {
        this.userRepository = new UserRepository();
        this.recipeRepository = RecipeRepository.getInstance();
        this.storage = new FileStorage(filesDir);

        // Load saved data
        storage.loadUsers().forEach(userRepository::add);
        storage.loadRecipes().forEach(recipeRepository::add);

        this.autoSave = new AutoSaveService(
                storage,
                recipeRepository::getAll,
                userRepository::getAll,
                autoSaveIntervalMillis
        );
        recipeRepository.addListener(autoSave);

        this.auth = new AuthController(userRepository);
        this.recipes = new RecipeController(recipeRepository);

        this.pushClient = new InMemoryPushClient();
        NotificationService notifications = new PushNotificationAdapter(pushClient);
        this.admin = new AdminController(recipeRepository, auth, notifications);
        this.reviews = new ReviewController(recipeRepository, recipes);
        favorites = new FavoritesController(recipes, recipeRepository);

        this.session = new Session();
    }

    /** Starts the background services. */
    public void start() {
        autoSave.start();
    }

    /** Saves all changes immediately. */
    public void saveNow() {
        autoSave.saveNow();
    }

    /** Saves all changes and stops background services. */
    public void shutdown() {
        autoSave.stop();
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public RecipeRepository getRecipeRepository() {
        return recipeRepository;
    }

    public AuthController getAuth() {
        return auth;
    }

    public RecipeController getRecipes() {
        return recipes;
    }

    public AdminController getAdmin() {
        return admin;
    }

    public ReviewController getReviews() {
        return reviews;
    }

    public Session getSession() {
        return session;
    }
    /** @return the favorites controller */
    public FavoritesController getFavorites() {
        return favorites;
    }

    public InMemoryPushClient getPushClient() {
        return pushClient;
    }

    /** Holds the currently logged-in user. */
    public static class Session {
        private User currentUser;

        public Optional<User> getCurrentUser() {
            return Optional.ofNullable(currentUser);
        }

        public void login(User user) {
            this.currentUser = user;
        }

        public void logout() {
            this.currentUser = null;
        }

        public boolean isLoggedIn() {
            return currentUser != null;
        }

        public boolean isAdmin() {
            return currentUser != null && UserFactory.ROLE_ADMIN.equals(currentUser.getRole());
        }
    }
}
