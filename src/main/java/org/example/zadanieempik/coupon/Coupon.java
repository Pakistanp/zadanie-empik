package org.example.zadanieempik.coupon;

import org.example.zadanieempik.coupon.entity.CouponEntity;

public record Coupon() {
    public static Coupon fromEntity(CouponEntity entity) {
        return new Coupon();
    }
}
