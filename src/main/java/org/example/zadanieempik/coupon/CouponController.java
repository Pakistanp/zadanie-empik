package org.example.zadanieempik.coupon;

import lombok.NonNull;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coupons")
public class CouponController {

    @PatchMapping()
    public Coupon activateCoupon(@NonNull final CouponCode code) {

        return new Coupon();
    }

}
