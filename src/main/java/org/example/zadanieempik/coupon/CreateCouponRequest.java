package org.example.zadanieempik.coupon;

import jakarta.validation.constraints.Min;

public record CreateCouponRequest(
        CouponCode code,
        @Min(1) int maxUsages,
        CountryCode countryCode
) {
}
