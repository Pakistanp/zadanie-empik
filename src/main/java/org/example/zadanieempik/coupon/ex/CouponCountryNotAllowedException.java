package org.example.zadanieempik.coupon.ex;

public class CouponCountryNotAllowedException extends RuntimeException {
    public CouponCountryNotAllowedException(String code, String actualCountry, String expectedCountry) {
        super("Coupon cannot be used in this country. code=%s, actual=%s, expected=%s"
                .formatted(code, actualCountry, expectedCountry));
    }
}
