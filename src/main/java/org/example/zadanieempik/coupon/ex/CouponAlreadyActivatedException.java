package org.example.zadanieempik.coupon.ex;

public class CouponAlreadyActivatedException extends RuntimeException {
    public CouponAlreadyActivatedException(String code, String userId) {
        super("Coupon already redeemed by user. code=%s, userId=%s".formatted(code, userId));    }
}
