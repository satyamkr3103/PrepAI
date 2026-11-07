package com.prepai.util;

import com.prepai.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {

    @Test
    void testFullNameValidation() {
        assertDoesNotThrow(() -> Validator.validateFullName("Ananya Kumar"));
        assertDoesNotThrow(() -> Validator.validateFullName("A"));
        assertTrue(Validator.isValidFullName("Valid Name"));

        ValidationException ex1 = assertThrows(ValidationException.class, () -> Validator.validateFullName(null));
        assertEquals("name", ex1.getField());

        ValidationException ex2 = assertThrows(ValidationException.class, () -> Validator.validateFullName("   "));
        assertEquals("name", ex2.getField());

        String tooLong = "A".repeat(81);
        ValidationException ex3 = assertThrows(ValidationException.class, () -> Validator.validateFullName(tooLong));
        assertEquals("name", ex3.getField());
        assertFalse(Validator.isValidFullName(tooLong));
    }

    @Test
    void testEmailValidation() {
        assertDoesNotThrow(() -> Validator.validateEmail("student@university.edu"));
        assertDoesNotThrow(() -> Validator.validateEmail("first.last+tag@sub.domain.co.in"));
        assertTrue(Validator.isValidEmail("john.doe@college.org"));

        ValidationException ex1 = assertThrows(ValidationException.class, () -> Validator.validateEmail(null));
        assertEquals("email", ex1.getField());

        ValidationException ex2 = assertThrows(ValidationException.class, () -> Validator.validateEmail("   "));
        assertEquals("email", ex2.getField());

        ValidationException ex3 = assertThrows(ValidationException.class, () -> Validator.validateEmail("invalid-email"));
        assertEquals("email", ex3.getField());

        ValidationException ex4 = assertThrows(ValidationException.class, () -> Validator.validateEmail("missing@domain"));
        assertEquals("email", ex4.getField());

        ValidationException ex5 = assertThrows(ValidationException.class, () -> Validator.validateEmail("@nodomain.com"));
        assertEquals("email", ex5.getField());

        assertFalse(Validator.isValidEmail("bad@format"));
    }

    @Test
    void testPasswordValidation() {
        assertDoesNotThrow(() -> Validator.validatePassword("ValidPass123"));

        ValidationException exNull = assertThrows(ValidationException.class, () -> Validator.validatePassword(null));
        assertEquals("password", exNull.getField());

        ValidationException exShort = assertThrows(ValidationException.class, () -> Validator.validatePassword("Pass1"));
        assertEquals("password", exShort.getField());

        ValidationException exNoDigit = assertThrows(ValidationException.class, () -> Validator.validatePassword("PasswordOnly"));
        assertEquals("password", exNoDigit.getField());

        ValidationException exNoUpper = assertThrows(ValidationException.class, () -> Validator.validatePassword("password123"));
        assertEquals("password", exNoUpper.getField());
    }

    @Test
    void testPasswordConfirmation() {
        assertDoesNotThrow(() -> Validator.validatePasswordConfirmation("Pass1234", "Pass1234"));

        ValidationException exNull = assertThrows(ValidationException.class,
                () -> Validator.validatePasswordConfirmation("Pass1234", null));
        assertEquals("confirm", exNull.getField());

        ValidationException exMismatch = assertThrows(ValidationException.class,
                () -> Validator.validatePasswordConfirmation("Pass1234", "Different1234"));
        assertEquals("confirm", exMismatch.getField());
    }
}

