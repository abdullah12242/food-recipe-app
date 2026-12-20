package com.abdullah.foodrecipeapp.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.exception.InvalidCredentialsException;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.model.UserFactory;
import com.abdullah.foodrecipeapp.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;

public class AuthControllerTest {

    private AuthController auth;

    @Before
    public void setUp() {
        auth = new AuthController(new UserRepository());
    }

    @Test
    public void constructor_nullRepository_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new AuthController(null));
    }

    @Test
    public void register_validData_returnsRegisteredUser() {
        RegisteredUser user = auth.register("Ali", "ali@mail.com", "secret1");
        assertEquals("Ali", user.getName());
        assertEquals("ali@mail.com", user.getEmail());
        assertEquals("REGISTERED_USER", user.getRole());
    }

    @Test
    public void register_validData_storesHashNotPlainPassword() {
        RegisteredUser user = auth.register("Ali", "ali@mail.com", "secret1");
        assertNotEquals("secret1", user.getPasswordHash());
    }

    @Test
    public void register_twoUsers_getDifferentIds() {
        RegisteredUser first = auth.register("Ali", "ali@mail.com", "secret1");
        RegisteredUser second = auth.register("Sara", "sara@mail.com", "secret1");
        assertNotEquals(first.getUserId(), second.getUserId());
    }

    @Test
    public void register_sameEmailTwice_throwsException() {
        auth.register("Ali", "ali@mail.com", "secret1");
        assertThrows(IllegalArgumentException.class,
                () -> auth.register("Other", "ali@mail.com", "secret2"));
    }

    @Test
    public void register_sameEmailDifferentCase_throwsException() {
        auth.register("Ali", "ali@mail.com", "secret1");
        assertThrows(IllegalArgumentException.class,
                () -> auth.register("Other", "ALI@Mail.com", "secret2"));
    }

    @Test
    public void register_blankName_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> auth.register(" ", "ali@mail.com", "secret1"));
    }

    @Test
    public void register_emailWithoutAt_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> auth.register("Ali", "alimail.com", "secret1"));
    }

    @Test
    public void register_emailWithoutDot_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> auth.register("Ali", "ali@mail", "secret1"));
    }

    @Test
    public void register_fiveCharPassword_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> auth.register("Ali", "ali@mail.com", "12345"));
    }

    @Test
    public void register_sixCharPassword_isAccepted() {
        RegisteredUser user = auth.register("Ali", "ali@mail.com", "123456");
        assertEquals("Ali", user.getName());
    }

    @Test
    public void login_correctCredentials_returnsUser() {
        RegisteredUser registered = auth.register("Ali", "ali@mail.com", "secret1");
        User loggedIn = auth.login("ali@mail.com", "secret1");
        assertEquals(registered.getUserId(), loggedIn.getUserId());
    }

    @Test
    public void login_emailInDifferentCase_returnsUser() {
        RegisteredUser registered = auth.register("Ali", "ali@mail.com", "secret1");
        User loggedIn = auth.login("ALI@MAIL.COM", "secret1");
        assertEquals(registered.getUserId(), loggedIn.getUserId());
    }

    @Test
    public void login_wrongPassword_throwsInvalidCredentialsException() {
        auth.register("Ali", "ali@mail.com", "secret1");
        assertThrows(InvalidCredentialsException.class,
                () -> auth.login("ali@mail.com", "wrong-password"));
    }

    @Test
    public void login_unknownEmail_throwsInvalidCredentialsException() {
        assertThrows(InvalidCredentialsException.class,
                () -> auth.login("nobody@mail.com", "secret1"));
    }

    @Test
    public void authorize_matchingRole_returnsTrue() {
        RegisteredUser user = auth.register("Ali", "ali@mail.com", "secret1");
        assertTrue(auth.authorize(user, UserFactory.ROLE_REGISTERED));
    }

    @Test
    public void authorize_otherRole_returnsFalse() {
        RegisteredUser user = auth.register("Ali", "ali@mail.com", "secret1");
        assertFalse(auth.authorize(user, UserFactory.ROLE_ADMIN));
    }

    @Test
    public void authorize_nullUser_returnsFalse() {
        assertFalse(auth.authorize(null, UserFactory.ROLE_REGISTERED));
    }
}