package com.example.esame;

import org.junit.Test;
import static org.junit.Assert.*;

public class ValidatorTest {

    // Metodi di validazione (logica specchio di quella in RegisterActivity)
    private boolean isFieldValid(String text) {
        return text != null && text.trim().length() > 0;
    }

    private boolean isPasswordStrong(String password) {
        return password != null && password.length() >= 6;
    }

    @Test
    public void testFieldValidation_EmptyName_ReturnsFalse() {
        assertFalse("Il nome non può essere vuoto", isFieldValid(""));
        assertFalse("Il nome non può contenere solo spazi", isFieldValid("   "));
    }

    @Test
    public void testFieldValidation_ValidAzienda_ReturnsTrue() {
        assertTrue(isFieldValid("Google"));
    }

    @Test
    public void testPassword_BoundaryConditions() {
        assertFalse("5 caratteri devono fallire", isPasswordStrong("12345"));
        assertTrue("6 caratteri devono passare", isPasswordStrong("123456"));
        assertTrue("Più di 6 caratteri devono passare", isPasswordStrong("passwordSicura123"));
    }

    @Test
    public void testEmail_ComplexFormats() {
        String validEmail = "luigi.verdi@universita.it";
        String invalidEmail = "mario@rossi@com";

        assertTrue(android.util.Patterns.EMAIL_ADDRESS.matcher(validEmail).matches());
        assertFalse(android.util.Patterns.EMAIL_ADDRESS.matcher(invalidEmail).matches());
    }
}