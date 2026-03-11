package org.example.zadanieempik.coupon;

import org.example.zadanieempik.coupon.entity.CouponActivationEntity;
import org.example.zadanieempik.coupon.entity.CouponEntity;
import org.example.zadanieempik.coupon.ex.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private Clock clock;
    @Mock
    private CouponRepository couponRepository;
    @Mock
    private CouponActivateRepository couponActivateRepository;
    @Mock
    private CountryResolver countryResolver;

    @InjectMocks
    private CouponService couponService;

    @Test
    void shouldCreateCoupon() {
        //given
        Instant now = Instant.now();
        CreateCouponRequest request = new CreateCouponRequest(new CouponCode("talon2026"), 2, new CountryCode("pl"));
        CouponEntity preparedEntity = new CouponEntity("TALON2026", now, 2, "pl");

        when(clock.instant()).thenReturn(now);
        when(couponRepository.save(any(CouponEntity.class))).thenReturn(preparedEntity);

        //when
        Coupon result = couponService.createCoupon(request);

        //then
        assertEquals(request.code().value(), result.code());
        assertEquals(now, result.createdAt());
        assertEquals(request.maxUsages(), result.maxUsages());
        assertEquals(0, result.currentUsages());
        assertEquals(request.countryCode().value(), result.countryCode().value());
    }

    @Test
    void shouldNotCreateCouponForDuplicateCode() {
        //given
        CreateCouponRequest duplicatedCodeRequest = new CreateCouponRequest(new CouponCode("TaLoN2026"), 5, new CountryCode("na"));

        when(couponRepository.save(any(CouponEntity.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        //when / then
        assertThrows(CouponAlreadyExistsException.class, () -> couponService.createCoupon(duplicatedCodeRequest));
    }

    @Test
    void shouldActivateCoupon() {
        //given
        ActivateCouponRequest request = getSimpleActivateRequest();
        String addressIp = "1.2.3.4";
        CouponEntity existingCoupon = getSimpleCouponEntity();
        CouponEntity refreshedCoupon = new CouponEntity(
                existingCoupon.getCode(),
                existingCoupon.getCreatedAt(),
                existingCoupon.getMaxUsages(),
                existingCoupon.getCountryCode()
        );
        setField(refreshedCoupon, "currentUsages", 1);

        when(couponRepository.findByCode("TALON2026")).thenReturn(Optional.of(existingCoupon));
        when(countryResolver.resolveCountryCode(addressIp)).thenReturn("PL");
        when(couponRepository.incrementUsageIfAvailable(any())).thenReturn(1);
        when(couponRepository.findById(any())).thenReturn(Optional.of(refreshedCoupon));

        //when
        Coupon result = couponService.activateCoupon(request, addressIp);

        //then
        verify(couponActivateRepository).saveAndFlush(any());
        verify(couponRepository).incrementUsageIfAvailable(any());

        assertEquals(1, result.currentUsages());
    }

    @Test
    void shouldNotActivateCouponForNotExisting() {
        //given
        ActivateCouponRequest request = getSimpleActivateRequest();
        String addressIp = "1.2.3.4";

        //when / then
        assertThrows(CouponNotFoundException.class, () -> couponService.activateCoupon(request, addressIp));
    }

    @Test
    void shouldNotActivateCouponForWrongCountry() {
        //given
        ActivateCouponRequest request = getSimpleActivateRequest();
        String addressIp = "1.2.3.4";
        CouponEntity existingCoupon = getSimpleCouponEntity();

        when(couponRepository.findByCode("TALON2026")).thenReturn(Optional.of(existingCoupon));
        when(countryResolver.resolveCountryCode(addressIp)).thenReturn("NA");

        //when / then
        assertThrows(CouponCountryNotAllowedException.class, () -> couponService.activateCoupon(request, addressIp));
    }

    @Test
    void shouldNotActivateCouponForAlreadyUsedBySameUser() {
        //given
        ActivateCouponRequest request = getSimpleActivateRequest();
        String addressIp = "1.2.3.4";
        CouponEntity existingCoupon = getSimpleCouponEntity();

        when(couponRepository.findByCode("TALON2026")).thenReturn(Optional.of(existingCoupon));
        when(countryResolver.resolveCountryCode(addressIp)).thenReturn("PL");

        when(couponActivateRepository.saveAndFlush(any(CouponActivationEntity.class)))
                .thenThrow(new DataIntegrityViolationException("constraint violation"));

        //when / then
        assertThrows(CouponAlreadyActivatedException.class, () -> couponService.activateCoupon(request, addressIp));
    }

    @Test
    void shouldNotActivateCouponLimitReached() {
        //given
        ActivateCouponRequest request = getSimpleActivateRequest();
        String addressIp = "1.2.3.4";
        CouponEntity existingCoupon = getSimpleCouponEntity();

        when(couponRepository.findByCode("TALON2026")).thenReturn(Optional.of(existingCoupon));
        when(countryResolver.resolveCountryCode(addressIp)).thenReturn("PL");
        when(couponRepository.incrementUsageIfAvailable(any())).thenReturn(0);

        //when / then
        assertThrows(CouponExhaustedException.class, () -> couponService.activateCoupon(request, addressIp));
    }

    private ActivateCouponRequest getSimpleActivateRequest() {
        return new ActivateCouponRequest(
                new CouponCode("TALON2026"),
                "user-1"
        );
    }

    private CouponEntity getSimpleCouponEntity() {
        return new CouponEntity(
                "TALON2026",
                Instant.now(),
                10,
                "PL"
        );
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}