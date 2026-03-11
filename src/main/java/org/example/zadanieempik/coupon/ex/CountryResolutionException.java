package org.example.zadanieempik.coupon.ex;

public class CountryResolutionException extends RuntimeException {

    private static final String ERROR_MESSAGE = "Cannot resolve country for IP";

    public CountryResolutionException() {
        super(ERROR_MESSAGE);
    }

    public CountryResolutionException(Exception ex) {
        super(ERROR_MESSAGE, ex);
    }
}
