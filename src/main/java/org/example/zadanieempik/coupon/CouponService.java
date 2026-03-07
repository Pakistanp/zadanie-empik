package org.example.zadanieempik.coupon;

import jakarta.transaction.Transactional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.example.zadanieempik.coupon.entity.CouponEntity;
import org.example.zadanieempik.coupon.ex.CouponAlreadyExistsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final Clock clock;

    @Transactional
    public Coupon createCoupon(@NonNull final CreateCouponRequest request) {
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

    public void activateCoupon(@NonNull CouponCode code) {
        final CouponEntity c = couponRepository.findById(1L)
                        .orElseThrow(() -> new IllegalArgumentException("Coupon not found"));
        validateCoupon(c);
    }

    private void validateCoupon(CouponEntity coupon) {
        validateCountry(coupon);
    }

    private void validateCountry(CouponEntity coupon) {

    }
}
