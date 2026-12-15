package com.inditex.prices.domain.price.valueobject;

import com.inditex.prices.domain.price.exception.InvalidPriorityException;

public record Priority(int value) implements Comparable<Priority> {

    public Priority {
        if (value < 0) {
            throw new InvalidPriorityException("Priority must not be negative: " + value);
        }
    }

    @Override
    public int compareTo(Priority other) {
        return Integer.compare(value, other.value);
    }
}
