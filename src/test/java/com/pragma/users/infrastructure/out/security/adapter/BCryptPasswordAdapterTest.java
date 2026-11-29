package com.pragma.users.infrastructure.out.security.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BCryptPasswordAdapterTest {

    @Test
    void shouldMatchTheOriginalPasswordAndRejectAnotherPassword() {
        BCryptPasswordAdapter adapter = new BCryptPasswordAdapter(new BCryptPasswordEncoder());
        String rawPassword = UUID.randomUUID().toString();

        String encodedPassword = adapter.encode(rawPassword);

        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(adapter.matches(rawPassword, encodedPassword));
        assertFalse(adapter.matches(UUID.randomUUID().toString(), encodedPassword));
    }
}
