package org.example.zadanieempik.coupon.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "coupon_activations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_coupon_activation_user", columnNames = {"coupon_id", "user_id"})
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CouponActivationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "coupon_id", nullable = false)
    private Long couponId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    public CouponActivationEntity(Long couponId, String userId) {
        this.couponId = couponId;
        this.userId = userId;
    }
}
