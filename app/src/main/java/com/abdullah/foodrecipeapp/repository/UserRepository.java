package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/** In-memory store of all users. */
public class UserRepository {

    private final Map<Integer, User> users = new ConcurrentHashMap<>();
    private final AtomicInteger lastId = new AtomicInteger(0);
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    /** @return a new unused user id */
    public int nextId() {
        return lastId.incrementAndGet();
    }

    /**
     * Registers a listener to be notified when the repository changes.
     *
     * @param listener the listener to add
     */
    public void addChangeListener(Runnable listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener must not be null");
        }
        listeners.add(listener);
    }

    /**
     * Adds a user.
     *
     * @param user the user, not null, with an id that is not used yet
     */
    public void add(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        if (users.putIfAbsent(user.getUserId(), user) != null) {
            throw new IllegalArgumentException("User id already exists: " + user.getUserId());
        }
        lastId.accumulateAndGet(user.getUserId(), Math::max);
        notifyListeners();
    }

    private void notifyListeners() {
        for (Runnable listener : listeners) {
            try {
                listener.run();
            } catch (Exception ignored) {
                // Ignore listener exceptions so remaining listeners and the caller continue safely
            }
        }
    }
    /**
     * Finds a user by id.
     *
     * @param userId the user id
     * @return the user, or empty if there is none
     */
    public Optional<User> findById(int userId) {
        return Optional.ofNullable(users.get(userId));
    }

    /**
     * Finds a user by e-mail, ignoring upper and lower case.
     *
     * @param email the e-mail to look for
     * @return the user, or empty if there is none
     */
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String wanted = email.trim();
        return users.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(wanted))
                .findFirst();
    }

    /** @return a copy of the list of all users */
    public List<User> getAll() {
        return new ArrayList<>(users.values());
    }
}
