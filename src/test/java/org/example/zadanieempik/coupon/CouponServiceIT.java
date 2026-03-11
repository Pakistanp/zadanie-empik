package org.example.zadanieempik.coupon;

import org.example.zadanieempik.coupon.ex.CouponAlreadyActivatedException;
import org.example.zadanieempik.coupon.ex.CouponAlreadyExistsException;
import org.example.zadanieempik.coupon.ex.CouponExhaustedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.password=")
class CouponServiceIT {

    @Autowired
    private CouponService couponService;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private CouponActivateRepository couponActivateRepository;

    @BeforeEach
    void setUp() {
        couponRepository.deleteAll();
        couponActivateRepository.deleteAll();
    }

    @Test
    void shouldCreateCoupon() {
        // given
        CreateCouponRequest request = new CreateCouponRequest(
                new CouponCode("talon2026"),
                10,
                new CountryCode("pl")
        );

        // when
        Coupon result = couponService.createCoupon(request);

        // then
        assertNotNull(result.id());
        assertEquals(request.code().value(), result.code());
        assertEquals(request.maxUsages(), result.maxUsages());
        assertEquals(0, result.currentUsages());
        assertEquals(request.countryCode().value(), result.countryCode().value());

        var persistedCoupon = couponRepository.findById(result.id());

        assertTrue(persistedCoupon.isPresent());
        assertEquals(request.code().value(), persistedCoupon.get().getCode());
        assertEquals(request.maxUsages(), persistedCoupon.get().getMaxUsages());
        assertEquals(0, persistedCoupon.get().getCurrentUsages());
        assertEquals(request.countryCode().value(), persistedCoupon.get().getCountryCode());
        assertNotNull(persistedCoupon.get().getCreatedAt());
    }

    @Test
    void shouldNotCreateDuplicatedCoupon() {
        // given
        CreateCouponRequest request = new CreateCouponRequest(
                new CouponCode("talon2026"),
                10,
                new CountryCode("pl")
        );
        couponService.createCoupon(request);

        // when / then
        assertThrows(CouponAlreadyExistsException.class, () -> couponService.createCoupon(request));
    }

    @Test
    void shouldActivateCoupon() {
        // given
        Coupon coupon = createSimpleCoupon();
        ActivateCouponRequest request = new ActivateCouponRequest(
                new CouponCode("talon2026"),
                "user-1"
        );
        String addressIp = "2.17.156.1";

        // when
        Coupon activatedCoupon = couponService.activateCoupon(request, addressIp);

        // then
        assertEquals(1, activatedCoupon.currentUsages());
    }

    @Test
    void shouldNotActivateCouponBySameUser() {
        // given
        createSimpleCoupon();
        ActivateCouponRequest request = new ActivateCouponRequest(
                new CouponCode("talon2026"),
                "user-1"
        );
        String addressIp = "2.17.156.1";

        couponService.activateCoupon(request, addressIp);

        // when / then
        assertThrows(CouponAlreadyActivatedException.class, () -> couponService.activateCoupon(request, addressIp));
    }

    @Test
    void shouldNotActivateCouponWhenUsageLimitReached() {
        // given
        Coupon coupon = createSimpleCoupon();
        useCuponByUser(coupon.code(), "user-1");
        useCuponByUser(coupon.code(), "user-2");
        String addressIp = "2.17.156.1";
        ActivateCouponRequest request = new ActivateCouponRequest(
                new CouponCode("talon2026"),
                "user-3"
        );

        // when / then
        assertThrows(CouponExhaustedException.class, () -> couponService.activateCoupon(request, addressIp));
    }

    @Test
    void shouldAllowOnlyMaxNumberOfUsagesForOneCoupon() throws Exception {
        // given
        Coupon coupon = createSimpleCoupon();

        int threads = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        CountDownLatch readyLatch = new CountDownLatch(threads);
        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<Boolean>> futures = new ArrayList<>();
        String addressIp = "2.17.156.1";

        // when
        for (int i = 0; i < threads; i++) {
            final String userId = "user-" + i;

            futures.add(executorService.submit(() -> {
                readyLatch.countDown();
                startLatch.await();

                try {
                    couponService.activateCoupon(
                            new ActivateCouponRequest(new CouponCode("talon2026"), userId),
                            addressIp
                    );
                    return true;
                } catch (Exception ex) {
                    return false;
                }
            }));
        }

        readyLatch.await();
        startLatch.countDown();

        int successCount = 0;
        int failureCount = 0;

        for (Future<Boolean> future : futures) {
            if (future.get()) {
                successCount++;
            } else {
                failureCount++;
            }
        }

        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);

        // then
        assertEquals(2, successCount);
        assertEquals(8, failureCount);

        var persistedCouponOptional = couponRepository.findById(coupon.id());
        assertTrue(persistedCouponOptional.isPresent());

        var persistedCoupon = persistedCouponOptional.get();
        assertEquals(2, persistedCoupon.getCurrentUsages());
    }

    private Coupon createSimpleCoupon() {
        CreateCouponRequest request = new CreateCouponRequest(
                new CouponCode("talon2026"),
                2,
                new CountryCode("pl")
        );
        return couponService.createCoupon(request);
    }

    private void useCuponByUser(String code, String userId) {
        ActivateCouponRequest request = new ActivateCouponRequest(
                new CouponCode(code),
                userId
        );
        String addressIp = "2.17.156.1";
        couponService.activateCoupon(request, addressIp);
    }
}