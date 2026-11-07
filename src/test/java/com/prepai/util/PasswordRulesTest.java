package com.prepai.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordRulesTest {

    @Test
    void testMinLength() {
        assertFalse(PasswordRules.hasMinLength(null));
        assertFalse(PasswordRules.hasMinLength(""));
        assertFalse(PasswordRules.hasMinLength("1234567"));
        assertTrue(PasswordRules.hasMinLength("12345678"));
        assertTrue(PasswordRules.hasMinLength("longer-password-123"));
    }

    @Test
    void testDigit() {
        assertFalse(PasswordRules.hasDigit(null));
        assertFalse(PasswordRules.hasDigit(""));
        assertFalse(PasswordRules.hasDigit("abcdefgh"));
        assertFalse(PasswordRules.hasDigit("ABCDEFGH"));
        assertTrue(PasswordRules.hasDigit("abcd5efgh"));
        assertTrue(PasswordRules.hasDigit("0"));
    }

    @Test
    void testUppercase() {
        assertFalse(PasswordRules.hasUppercase(null));
        assertFalse(PasswordRules.hasUppercase(""));
        assertFalse(PasswordRules.hasUppercase("abcdefgh"));
        assertFalse(PasswordRules.hasUppercase("12345678"));
        assertTrue(PasswordRules.hasUppercase("abcdEfgh"));
        assertTrue(PasswordRules.hasUppercase("Z"));
    }

    @Test
    void testIsValidCombined() {
        assertFalse(PasswordRules.isValid(null));
        assertFalse(PasswordRules.isValid(""));
        assertFalse(PasswordRules.isValid("Pass1"));
        assertFalse(PasswordRules.isValid("passwordonly"));
        assertFalse(PasswordRules.isValid("PASSWORDONLY"));
        assertFalse(PasswordRules.isValid("123456789"));
        assertFalse(PasswordRules.isValid("PasswordOnly"));
        assertFalse(PasswordRules.isValid("password123"));
        assertTrue(PasswordRules.isValid("Password123"));
        assertTrue(PasswordRules.isValid("A1bcdefg"));
    }
}

