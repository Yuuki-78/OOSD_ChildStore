package com.oosd.childstore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class FormatHelperTest {

    private final FormatHelper formatHelper = new FormatHelper();

    @Test
    void formatsVndWithoutDecimalPart() {
        assertEquals("450.000 ₫", formatHelper.formatVnd(450000L));
    }

    @Test
    void formatsInstantInVietnamTimezone() {
        Instant instant = Instant.parse("2026-12-27T17:30:00Z");

        assertEquals("28/12/2026 00:30", formatHelper.formatDateTime(instant));
    }
}
