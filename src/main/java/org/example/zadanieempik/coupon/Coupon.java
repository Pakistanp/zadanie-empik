package org.example.zadanieempik.coupon;

import org.example.zadanieempik.coupon.entity.CouponEntity;

import java.time.Instant;

public record Coupon(Long id,
                     String code,
                     Instant createdAt,
                     int maxUsages,
                     int currentUsages,
                     CountryCode countryCode) {

    public static Coupon fromEntity(CouponEntity entity) {
        return new Coupon(
                entity.getId(),
                entity.getCode(),
                entity.getCreatedAt(),
                entity.getMaxUsages(),
                entity.getCurrentUsages(),
                new CountryCode(entity.getCountryCode())
        );
    }
}
