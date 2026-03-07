package org.example.zadanieempik.coupon;

import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @PostMapping()
    public Coupon createCoupon(@Valid @RequestBody final CreateCouponRequest request) {
        return couponService.createCoupon(request);
    }

//    @PatchMapping()
//    public Coupon activateCoupon(@NonNull final CouponCode code) {
//        couponService.activateCoupon(code);
//        return new Coupon();
//    }

}
