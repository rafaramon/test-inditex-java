package com.inditex.prices.domain.shared.valueobject;

import com.inditex.prices.domain.shared.exception.InvalidDateRangeException;
import java.time.LocalDateTime;

public record DateRange(LocalDateTime start, LocalDateTime end) {

    public DateRange {
        if (start == null || end == null) {
            throw new InvalidDateRangeException("Start and end dates are required");
        }
        if (end.isBefore(start)) {
            throw new InvalidDateRangeException("End date %s is before start date %s".formatted(end, start));
        }
    }
}
