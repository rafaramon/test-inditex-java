package com.inditex.prices.domain.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.inditex.prices.domain.shared.exception.InvalidDateRangeException;
import com.inditex.prices.domain.shared.valueobject.DateRange;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class DateRangeTest {

    private static final LocalDateTime START = LocalDateTime.of(2020, 6, 14, 0, 0);

    @Test
    void acceptsARangeOfASingleInstant() {
        assertEquals(START, new DateRange(START, START).end());
    }

    @Test
    void rejectsAnEndBeforeTheStart() {
        assertThrows(InvalidDateRangeException.class, () -> new DateRange(START, START.minusSeconds(1)));
    }

    @Test
    void rejectsAMissingStartOrEnd() {
        assertThrows(InvalidDateRangeException.class, () -> new DateRange(null, START));
        assertThrows(InvalidDateRangeException.class, () -> new DateRange(START, null));
    }
}
