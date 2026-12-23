package com.abdullah.foodrecipeapp.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class UserRepositoryTest {

    private UserRepository repo;
    private int calls;

    private User user(int id, String email) {
        return new RegisteredUser(id, "User " + id, email, "h");
    }

    @Before
    public void setUp() {
        repo = new UserRepository();
        calls = 0;
    }

    @Test
    public void add_newUser_canBeFoundByEmail() {
        repo.add(user(1, "ali@mail.com"));
        assertTrue(repo.findByEmail("ali@mail.com").isPresent());
    }

    @Test
    public void add_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> repo.add(null));
    }

    @Test
    public void add_duplicateId_throwsException() {
        repo.add(user(1, "ali@mail.com"));
        assertThrows(IllegalArgumentException.class, () -> repo.add(user(1, "other@mail.com")));
    }

    @Test
    public void nextId_afterAddingUserWithHighId_returnsHigherId() {
        repo.add(user(50, "ali@mail.com"));
        assertTrue(repo.nextId() > 50);
    }

    @Test
    public void findByEmail_differentCase_findsUser() {
        repo.add(user(1, "ali@mail.com"));
        assertTrue(repo.findByEmail("  ALI@Mail.com ").isPresent());
    }

    @Test
    public void findByEmail_null_returnsEmpty() {
        assertFalse(repo.findByEmail(null).isPresent());
    }

    @Test
    public void getAll_changingReturnedList_doesNotAffectRepository() {
        repo.add(user(1, "ali@mail.com"));
        List<User> copy = repo.getAll();
        copy.clear();
        assertEquals(1, repo.getAll().size());
    }

    @Test
    public void addChangeListener_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> repo.addChangeListener(null));
    }

    @Test
    public void add_newUser_notifiesListener() {
        repo.addChangeListener(() -> calls++);
        repo.add(user(1, "ali@mail.com"));
        assertEquals(1, calls);
    }

    @Test
    public void add_duplicateId_doesNotNotifyAgain() {
        repo.addChangeListener(() -> calls++);
        repo.add(user(1, "ali@mail.com"));
        assertThrows(IllegalArgumentException.class, () -> repo.add(user(1, "other@mail.com")));
        assertEquals(1, calls);
    }

    @Test
    public void add_twoListeners_bothAreNotified() {
        int[] second = {0};
        repo.addChangeListener(() -> calls++);
        repo.addChangeListener(() -> second[0]++);
        repo.add(user(1, "ali@mail.com"));
        assertEquals(1, calls);
        assertEquals(1, second[0]);
    }

    @Test
    public void add_failingListener_doesNotStopOthersOrTheAdd() {
        repo.addChangeListener(() -> {
            throw new IllegalStateException("boom");
        });
        repo.addChangeListener(() -> calls++);
        repo.add(user(1, "ali@mail.com"));
        assertEquals(1, calls);
        assertTrue(repo.findByEmail("ali@mail.com").isPresent());
    }

    @Test
    public void findById_existingUser_returnsIt() {
        repo.add(user(4, "ali@mail.com"));
        assertEquals("User 4", repo.findById(4).get().getName());
    }

    @Test
    public void findById_unknownId_returnsEmpty() {
        assertFalse(repo.findById(99).isPresent());
    }
}