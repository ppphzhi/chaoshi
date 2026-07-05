package com.campus.market.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordConfigTest {
    private final PasswordEncoder passwordEncoder = new PasswordConfig().passwordEncoder();

    @Test
    void passwordEncoderStoresNewPasswordsAsBcrypt() {
        String encoded = passwordEncoder.encode("123456");

        assertTrue(encoded.startsWith("{bcrypt}"));
        assertFalse(encoded.contains("{noop}"));
        assertTrue(passwordEncoder.matches("123456", encoded));
    }

    @Test
    void passwordEncoderMatchesSeedBcryptPasswords() {
        assertTrue(passwordEncoder.matches("123456",
                "{bcrypt}$2a$10$OSUe.4zzCm0sUMJM1MX1WOf0krRlp.W7UmuO/r1u5W8i/vpxFE6Ty"));
        assertTrue(passwordEncoder.matches("123456",
                "{bcrypt}$2a$10$aT2jXU4jh.uDMCqOHj6Mne764uEv4wmJLICq0/qvPZqPIqH52jTpO"));
        assertTrue(passwordEncoder.matches("123456",
                "{bcrypt}$2a$10$He2dTVc/1LMg3zVY5EGli.BHTpWg5uCgPYdLjN/moc7ZNrfsgMfva"));
    }
}
