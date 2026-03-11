package org.example.zadanieempik.coupon;

import org.example.zadanieempik.coupon.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<CouponEntity, Long> {

    Optional<CouponEntity> findByCode(String code);

    @Modifying(clearAutomatically = true)
    @Query("""
            update CouponEntity c
               set c.currentUsages = c.currentUsages + 1
             where c.id = :couponId
               and c.currentUsages < c.maxUsages
            """)
    int incrementUsageIfAvailable(Long couponId);
}
