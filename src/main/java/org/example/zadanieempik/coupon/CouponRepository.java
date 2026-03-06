package org.example.zadanieempik.coupon;

import org.example.zadanieempik.coupon.entity.CouponE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponRepository extends JpaRepository<CouponE, Long> {

}
