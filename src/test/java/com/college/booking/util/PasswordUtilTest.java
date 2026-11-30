package com.college.booking.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashAndVerifyRoundTrip() {
        String hash1 = PasswordUtil.hashPassword("staff123");
        String hash2 = PasswordUtil.hashPassword("staff123");

        assertNotNull(hash1);
        assertTrue(hash1.contains(":"));
        assertNotEquals(hash1, hash2, "Random salt should produce different hashes");
        assertTrue(PasswordUtil.verifyPassword("staff123", hash1));
        assertTrue(PasswordUtil.verifyPassword("staff123", hash2));
        assertFalse(PasswordUtil.verifyPassword("wrong", hash1));
        assertFalse(PasswordUtil.verifyPassword("staff123", "invalid-format"));
    }

    @Test
    void rejectsEmptyPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(""));
    }
}
