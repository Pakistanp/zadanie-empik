package org.example.zadanieempik.coupon;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.example.zadanieempik.coupon.entity.CouponE;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    public void activateCoupon(@NonNull CouponCode code) {
        final CouponE c = couponRepository.findById(1L)
                        .orElseThrow(() -> new IllegalArgumentException("Coupon not found"));
        validateCoupon(c);
    }

    private void validateCoupon(CouponE code) {

    }
}
