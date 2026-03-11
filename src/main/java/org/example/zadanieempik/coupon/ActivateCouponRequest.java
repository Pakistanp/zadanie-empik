package org.example.zadanieempik.coupon;

import jakarta.validation.constraints.NotBlank;

public record ActivateCouponRequest(
        CouponCode code,
        @NotBlank String userId
) {
}
