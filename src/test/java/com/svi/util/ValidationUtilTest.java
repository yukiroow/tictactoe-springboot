package com.svi.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValidationUtilTest {
    @Test
    void validateLobbyCodeReturnsUppercaseForMixedCaseInput() {
        assertEquals("A1B2C3", ValidationUtil.validateLobbyCode("a1b2c3"));
    }
}
