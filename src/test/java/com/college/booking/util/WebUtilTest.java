package com.college.booking.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebUtilTest {

    @Test
    void parsePositiveIntValidAndInvalid() {
        assertEquals(12, WebUtil.parsePositiveInt(" 12 ", "Passenger Count"));
        assertThrows(IllegalArgumentException.class, () -> WebUtil.parsePositiveInt("0", "Passenger Count"));
        assertThrows(IllegalArgumentException.class, () -> WebUtil.parsePositiveInt("-5", "Passenger Count"));
        assertThrows(IllegalArgumentException.class, () -> WebUtil.parsePositiveInt("abc", "Passenger Count"));
        assertThrows(IllegalArgumentException.class, () -> WebUtil.parsePositiveInt("  ", "Passenger Count"));
    }

    @Test
    void requireNonBlankTrimsAndValidates() {
        assertEquals("Pune Campus", WebUtil.requireNonBlank("  Pune Campus  ", "Destination"));
        assertThrows(IllegalArgumentException.class, () -> WebUtil.requireNonBlank("   ", "Destination"));
        assertThrows(IllegalArgumentException.class, () -> WebUtil.requireNonBlank(null, "Destination"));
    }
}
