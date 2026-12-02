package services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void correctPasswordMatches() {
        String hash = PasswordUtil.hashPassword("fog123");

        assertTrue(PasswordUtil.checkPassword("fog123", hash));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        String hash = PasswordUtil.hashPassword("fog123");

        assertFalse(PasswordUtil.checkPassword("forkert", hash));
    }

    @Test
    void hashIsNotThePassword() {
        String hash = PasswordUtil.hashPassword("fog123");

        assertNotEquals("fog123", hash);
    }

    @Test
    void samePasswordGivesDifferentHash() {
        String hash1 = PasswordUtil.hashPassword("fog123");
        String hash2 = PasswordUtil.hashPassword("fog123");

        assertNotEquals(hash1, hash2);
    }
}