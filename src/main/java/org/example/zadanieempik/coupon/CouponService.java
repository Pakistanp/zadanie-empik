package org.example.zadanieempik.coupon;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.zadanieempik.coupon.entity.CouponActivationEntity;
import org.example.zadanieempik.coupon.entity.CouponEntity;
import org.example.zadanieempik.coupon.ex.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponActivateRepository couponActivateRepository;
    private final CountryResolver countryResolver;
    private final Clock clock;

    @Transactional
    public Coupon createCoupon(final CreateCouponRequest request) {
        final CouponEntity couponEntity = new CouponEntity(
                request.code().value(),
                Instant.now(clock),
                request.maxUsages(),
                request.countryCode().value());
        try {
            return Coupon.fromEntity(couponRepository.save(couponEntity));
        } catch (DataIntegrityViolationException e) {
            throw new CouponAlreadyExistsException(request.code().value());
        }
    }

    @Transactional
    public Coupon activateCoupon(final ActivateCouponRequest request, final String addressIp) {
        final CouponEntity coupon = couponRepository.findByCode(request.code().value())
                        .orElseThrow(() -> new CouponNotFoundException(request.code().value()));
        validateCountry(coupon, addressIp);

        try {
            couponActivateRepository.saveAndFlush(new CouponActivationEntity(coupon.getId(), request.userId()));
        } catch (DataIntegrityViolationException ex) {
            throw new CouponAlreadyActivatedException(request.code().value(), request.userId());
        }

        int updatedRows = couponRepository.incrementUsageIfAvailable(coupon.getId());
        if (updatedRows == 0) {
            throw new CouponExhaustedException(request.code().value());
        }

        final CouponEntity refreshedCoupon = couponRepository.findById(coupon.getId())
                .orElseThrow(() -> new CouponNotFoundException(request.code().value()));

        return Coupon.fromEntity(refreshedCoupon);
    }

    private void validateCountry(CouponEntity coupon, String addressIp) {
        String resolvedCountry = countryResolver.resolveCountryCode(addressIp);
        if(!coupon.getCountryCode().equals(resolvedCountry)) {
            throw new CouponCountryNotAllowedException(coupon.getCode(), resolvedCountry, coupon.getCountryCode());
        }
    }

}
