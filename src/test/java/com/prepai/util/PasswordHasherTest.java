package com.prepai.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    private PasswordHasher hasher;

    @BeforeEach
    void setUp() {
        hasher = new PasswordHasher(1000);
    }

    @Test
    void testHashFormat() {
        String hash = hasher.hash("SecurePass123");
        assertNotNull(hash);

        String[] parts = hash.split("\\$");
        assertEquals(4, parts.length);
        assertEquals("pbkdf2", parts[0]);
        assertEquals("1000", parts[1]);
        assertFalse(parts[2].isEmpty());
        assertFalse(parts[3].isEmpty());
    }

    @Test
    void testSaltDivergence() {
        String hash1 = hasher.hash("IdenticalPassword1");
        String hash2 = hasher.hash("IdenticalPassword1");

        assertNotEquals(hash1, hash2);

        String[] parts1 = hash1.split("\\$");
        String[] parts2 = hash2.split("\\$");
        assertNotEquals(parts1[2], parts2[2]);
        assertNotEquals(parts1[3], parts2[3]);
    }

    @Test
    void testVerifyTrueAndFalse() {
        String password = "CorrectPassword9";
        String hash = hasher.hash(password);

        assertTrue(hasher.verify(password, hash));
        assertFalse(hasher.verify("WrongPassword9", hash));
        assertFalse(hasher.verify("", hash));
        assertFalse(hasher.verify(null, hash));
    }

    @Test
    void testMalformedStoredHashNeverThrows() {
        assertFalse(hasher.verify("pwd", null));
        assertFalse(hasher.verify("pwd", ""));
        assertFalse(hasher.verify("pwd", "not-a-hash"));
        assertFalse(hasher.verify("pwd", "pbkdf2$1000$badSalt$badHash"));
        assertFalse(hasher.verify("pwd", "sha256$1000$YWJj$ZGVm"));
        assertFalse(hasher.verify("pwd", "pbkdf2$abc$YWJj$ZGVm"));
        assertFalse(hasher.verify("pwd", "pbkdf2$1000$short"));
        assertFalse(hasher.verify("pwd", "pbkdf2$1000$c2FsdHNhbHRzYWx0c2FsdA==$aGFzaA=="));
    }

    @Test
    void testIterationBoundaries() {
        assertThrows(IllegalArgumentException.class, () -> new PasswordHasher(0));
        assertThrows(IllegalArgumentException.class, () -> new PasswordHasher(-10));
        assertThrows(IllegalArgumentException.class, () -> new PasswordHasher(2000001));

        assertFalse(hasher.verify("pwd", "pbkdf2$0$c2FsdHNhbHRzYWx0c2FsdA==$aGFzaGhhc2hoYXNoaGFzaGhhc2hoYXNoaGFzaGhhc2g="));
        assertFalse(hasher.verify("pwd", "pbkdf2$2000001$c2FsdHNhbHRzYWx0c2FsdA==$aGFzaGhhc2hoYXNoaGFzaGhhc2hoYXNoaGFzaGhhc2g="));
    }

    @Test
    void testDefaultConstructorUsesAppConfig() {
        PasswordHasher defaultHasher = new PasswordHasher();
        String hash = defaultHasher.hash("QuickTest9");
        assertTrue(hash.startsWith("pbkdf2$600000$"));
        assertTrue(defaultHasher.verify("QuickTest9", hash));
    }
}

