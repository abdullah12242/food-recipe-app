package com.abdullah.foodrecipeapp.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordHasherTest {

    @Test
    public void hash_validPassword_returnsSaltAndHashParts() {
        String stored = PasswordHasher.hash("secret1");
        assertEquals(2, stored.split(":").length);
        assertNotEquals("secret1", stored);
    }

    @Test
    public void hash_samePasswordTwice_givesDifferentResults() {
        assertNotEquals(PasswordHasher.hash("secret1"), PasswordHasher.hash("secret1"));
    }

    @Test
    public void hash_emptyPassword_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
    }

    @Test
    public void hash_nullPassword_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }

    @Test
    public void verify_correctPassword_returnsTrue() {
        String stored = PasswordHasher.hash("secret1");
        assertTrue(PasswordHasher.verify("secret1", stored));
    }

    @Test
    public void verify_wrongPassword_returnsFalse() {
        String stored = PasswordHasher.hash("secret1");
        assertFalse(PasswordHasher.verify("secret2", stored));
    }

    @Test
    public void verify_nullPassword_returnsFalse() {
        String stored = PasswordHasher.hash("secret1");
        assertFalse(PasswordHasher.verify(null, stored));
    }

    @Test
    public void verify_noSeparator_returnsFalse() {
        assertFalse(PasswordHasher.verify("secret1", "nocolon"));
    }

    @Test
    public void verify_invalidBase64_returnsFalse() {
        assertFalse(PasswordHasher.verify("secret1", "!!!:???"));
    }
}