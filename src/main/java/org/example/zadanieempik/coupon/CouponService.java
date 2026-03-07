package org.example.zadanieempik.coupon;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.example.zadanieempik.coupon.entity.CouponEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    public void activateCoupon(@NonNull CouponCode code) {
        final CouponEntity c = couponRepository.findById(1L)
                        .orElseThrow(() -> new IllegalArgumentException("Coupon not found"));
        validateCoupon(c);
    }

    private void validateCoupon(CouponEntity coupon) {
        validateCountry(coupon);
    }

    private void validateCountry(CouponEntity coupon) {

    }
}
