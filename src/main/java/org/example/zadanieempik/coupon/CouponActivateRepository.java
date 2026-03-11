package org.example.zadanieempik.coupon;

import org.example.zadanieempik.coupon.entity.CouponActivationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponActivateRepository extends JpaRepository<CouponActivationEntity, Long> {
}
