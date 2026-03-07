package org.example.zadanieempik.coupon;

import java.util.regex.Pattern;

public record CountryCode(String value) {

    private static final Pattern COUNTRY_CODE_PATTERN = Pattern.compile("^[A-Za-z]{2}$");

    public CountryCode {
        if (value == null || !COUNTRY_CODE_PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Invalid country code");
        }
        value = value.toUpperCase();
    }
}
