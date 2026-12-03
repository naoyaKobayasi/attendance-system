package com.example.attendance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordGeneratorTest {

    @Test
    void generatesTwelveCharsWithLetterAndDigit() {
        for (int i = 0; i < 200; i++) {
            String p = PasswordGenerator.generate();
            assertEquals(12, p.length());
            assertTrue(p.matches(".*[A-Za-z].*"));
            assertTrue(p.matches(".*[0-9].*"));
        }
    }
}
