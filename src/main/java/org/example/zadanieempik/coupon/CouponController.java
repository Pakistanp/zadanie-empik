package org.example.zadanieempik.coupon;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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

    @PatchMapping("/activate")
    public Coupon activateCoupon(@Valid @RequestBody final ActivateCouponRequest couponRequest,
                                 final HttpServletRequest httpServletRequest) {
        return couponService.activateCoupon(couponRequest, getClientIp(httpServletRequest));
    }

    private String getClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

}
