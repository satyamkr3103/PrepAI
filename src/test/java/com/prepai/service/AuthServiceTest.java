package com.prepai.service;

import com.prepai.dao.UserDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.AuthenticationException;
import com.prepai.exception.DatabaseException;
import com.prepai.exception.ValidationException;
import com.prepai.model.User;
import com.prepai.util.Messages;
import com.prepai.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private UserDao userDao;
    private PasswordHasher testHasher;
    private AuthService authService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("auth_test.db").toString();
        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        userDao = new SqliteUserDao(dbManager);
        testHasher = new PasswordHasher(1000);
        authService = new AuthService(userDao, testHasher);
    }

    @Test
    void testRegisterSuccess() throws Exception {
        User registered = authService.register(
                "Ananya Kumar",
                "ananya@university.edu",
                "SecurePass123",
                "SecurePass123"
        );

        assertNotNull(registered);
        assertTrue(registered.getId() > 0);
        assertEquals("Ananya Kumar", registered.getFullName());
        assertEquals("ananya@university.edu", registered.getEmail());
        assertNull(registered.getPasswordHash());

        Optional<User> stored = userDao.findByEmail("ananya@university.edu");
        assertTrue(stored.isPresent());
        assertNotNull(stored.get().getPasswordHash());
        assertTrue(testHasher.verify("SecurePass123", stored.get().getPasswordHash()));
    }

    @Test
    void testRegisterDuplicateEmailCaseInsensitive() throws Exception {
        authService.register(
                "First User",
                "student@college.edu",
                "ValidPass1",
                "ValidPass1"
        );

        ValidationException ex = assertThrows(ValidationException.class, () ->
                authService.register(
                        "Second User",
                        "STUDENT@COLLEGE.EDU",
                        "OtherPass2",
                        "OtherPass2"
                )
        );

        assertEquals("email", ex.getField());
        assertEquals(Messages.EMAIL_EXISTS, ex.getMessage());
    }

    @Test
    void testRegisterPasswordMismatch() {
        ValidationException ex = assertThrows(ValidationException.class, () ->
                authService.register(
                        "Test Student",
                        "test@university.edu",
                        "ValidPass1",
                        "MismatchPass1"
                )
        );

        assertEquals("confirm", ex.getField());
        assertEquals(Messages.PASSWORDS_DONT_MATCH, ex.getMessage());
    }

    @Test
    void testRegisterWeakPassword() {
        ValidationException ex = assertThrows(ValidationException.class, () ->
                authService.register(
                        "Test Student",
                        "test@university.edu",
                        "weak",
                        "weak"
                )
        );

        assertEquals("password", ex.getField());
    }

    @Test
    void testLoginSuccess() throws Exception {
        authService.register(
                "Rohit Sharma",
                "rohit@cricket.org",
                "CaptainHitman45",
                "CaptainHitman45"
        );

        User loggedIn = authService.login("rohit@cricket.org", "CaptainHitman45");

        assertNotNull(loggedIn);
        assertEquals("Rohit Sharma", loggedIn.getFullName());
        assertEquals("rohit@cricket.org", loggedIn.getEmail());
        assertNull(loggedIn.getPasswordHash());
    }

    @Test
    void testLoginUniformErrorMessageForUnknownEmail() {
        AuthenticationException ex = assertThrows(AuthenticationException.class, () ->
                authService.login("nonexistent@university.edu", "Password123")
        );

        assertEquals("Incorrect email or password.", ex.getMessage());
    }

    @Test
    void testLoginUniformErrorMessageForBadPassword() throws Exception {
        authService.register(
                "Alice Smith",
                "alice@university.edu",
                "CorrectPassword9",
                "CorrectPassword9"
        );

        AuthenticationException ex = assertThrows(AuthenticationException.class, () ->
                authService.login("alice@university.edu", "WrongPassword9")
        );

        assertEquals("Incorrect email or password.", ex.getMessage());
    }

    @Test
    void testLoginBlankFieldsValidation() {
        ValidationException exEmail = assertThrows(ValidationException.class, () ->
                authService.login("", "Pass1234")
        );
        assertEquals("email", exEmail.getField());

        ValidationException exPass = assertThrows(ValidationException.class, () ->
                authService.login("user@test.com", "")
        );
        assertEquals("password", exPass.getField());
    }
}

