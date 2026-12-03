package com.example.studysync;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.studysync.util.PasswordUtils;

public class PasswordUtilsTest {

    @Test
    public void testHashPassword_valid() {
        String hash1 = PasswordUtils.hashPassword("secret123");
        String hash2 = PasswordUtils.hashPassword("secret123");
        String hashDifferent = PasswordUtils.hashPassword("otherPassword");

        assertNotNull(hash1);
        assertEquals(64, hash1.length()); // SHA-256 hex string length
        assertEquals(hash1, hash2);
        assertNotEquals(hash1, hashDifferent);
    }

    @Test
    public void testVerifyPassword() {
        String password = "mySecurePassword!";
        String hash = PasswordUtils.hashPassword(password);

        assertTrue(PasswordUtils.verifyPassword("mySecurePassword!", hash));
        assertFalse(PasswordUtils.verifyPassword("wrongPassword", hash));
        assertFalse(PasswordUtils.verifyPassword(null, hash));
        assertFalse(PasswordUtils.verifyPassword(password, null));
    }
}
