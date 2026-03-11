package org.example.zadanieempik.coupon.ex;

public class CouponExhaustedException extends RuntimeException {
    public CouponExhaustedException(String code) {
        super("Coupon usage limit reached: " + code);
    }
}
