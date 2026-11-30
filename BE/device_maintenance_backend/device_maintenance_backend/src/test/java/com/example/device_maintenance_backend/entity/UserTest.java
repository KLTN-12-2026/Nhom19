package com.example.device_maintenance_backend.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    private User user() {
        return new User("tester", "old-hash", "tester@example.com", null, "Tester", new Role());
    }

    @Test
    void passwordChangeInvalidatesExistingTokens() {
        var user = user();
        long version = user.getTokenVersion();

        user.changePassword("new-hash");

        assertEquals("new-hash", user.getPassword());
        assertEquals(version + 1, user.getTokenVersion());
    }

    @Test
    void deactivationInvalidatesTokensAndRemovesAvailability() {
        var user = user();
        user.setAvailable(true);
        long version = user.getTokenVersion();

        user.setActive(false);

        assertFalse(user.isActive());
        assertFalse(user.isAvailable());
        assertEquals(version + 1, user.getTokenVersion());
    }

    @Test
    void settingTheSameAccountStatusDoesNotInvalidateTokensAgain() {
        var user = user();
        user.setActive(false);
        long version = user.getTokenVersion();

        user.setActive(false);

        assertEquals(version, user.getTokenVersion());
    }

    @Test
    void deletionDisablesAccountAndInvalidatesTokens() {
        var user = user();
        user.setAvailable(true);
        long version = user.getTokenVersion();

        user.softDelete();

        assertTrue(user.isDeleted());
        assertFalse(user.isActive());
        assertFalse(user.isAvailable());
        assertEquals(version + 1, user.getTokenVersion());
    }
}
