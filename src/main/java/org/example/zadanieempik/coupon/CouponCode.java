package org.example.zadanieempik.coupon;

public record CouponCode(String value) {
    public CouponCode {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Coupon code must not be blank");
        }
        value = value.trim().toUpperCase();
    }
}
