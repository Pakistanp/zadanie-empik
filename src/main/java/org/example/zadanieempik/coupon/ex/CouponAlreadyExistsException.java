package org.example.zadanieempik.coupon.ex;

public class CouponAlreadyExistsException extends RuntimeException {
    public CouponAlreadyExistsException(String code) {
        super("Coupon already exists: " + code);
    }
}
