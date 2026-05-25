package com.quaidi.smartlocker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PickupCodeUtilTest {

    @Test
    void generatedPickupCodeShouldBeSixDigits() {
        String code = PickupCodeUtil.generatePickupCode();

        assertTrue(PickupCodeUtil.isValidPickupCode(code));
    }

    @Test
    void invalidPickupCodeShouldBeRejected() {
        assertFalse(PickupCodeUtil.isValidPickupCode(null));
        assertFalse(PickupCodeUtil.isValidPickupCode("12345"));
        assertFalse(PickupCodeUtil.isValidPickupCode("ABC123"));
    }
}
