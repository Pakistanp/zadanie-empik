package org.example.zadanieempik.coupon;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public record CouponCode(String value) {
    @JsonCreator
    public CouponCode {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Coupon code must not be blank");
        }
        value = value.trim().toUpperCase();
    }

    @JsonValue
    public String value() {
        return value;
    }
}
