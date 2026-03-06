package org.example.zadanieempik.coupon;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @PatchMapping()
    public Coupon activateCoupon(@NonNull final CouponCode code) {
        couponService.activateCoupon(code);
        return new Coupon();
    }

}
