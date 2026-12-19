package com.abdullah.foodrecipeapp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class UserFactoryTest {

    @Test
    public void create_registeredRole_returnsRegisteredUser() {
        User user = UserFactory.create(UserFactory.ROLE_REGISTERED, 1, "Ali", "ali@mail.com", "h");
        assertTrue(user instanceof RegisteredUser);
        assertEquals("REGISTERED_USER", user.getRole());
    }

    @Test
    public void create_adminRole_returnsAdministrator() {
        User user = UserFactory.create(UserFactory.ROLE_ADMIN, 2, "Sara", "sara@mail.com", "h");
        assertTrue(user instanceof Administrator);
        assertEquals("ADMINISTRATOR", user.getRole());
    }

    @Test
    public void create_validRole_keepsTheGivenData() {
        User user = UserFactory.create(UserFactory.ROLE_REGISTERED, 7, "Ali", "ali@mail.com", "h");
        assertEquals(7, user.getUserId());
        assertEquals("ali@mail.com", user.getEmail());
    }

    @Test
    public void create_unknownRole_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> UserFactory.create("CHEF", 3, "Zed", "z@mail.com", "h"));
    }

    @Test
    public void create_nullRole_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> UserFactory.create(null, 4, "Zed", "z@mail.com", "h"));
    }
}