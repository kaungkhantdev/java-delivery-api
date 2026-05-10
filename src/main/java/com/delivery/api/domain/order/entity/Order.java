package com.delivery.api.domain.order.entity;

import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import com.delivery.api.domain.user.entity.User;
import com.delivery.api.shared.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private Driver driver;                  // Assigned after READY_FOR_PICKUP

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal deliveryFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    // Delivery address snapshot (taken at order time)
    @Column(nullable = false)
    private String deliveryAddress;

    @Column(nullable = false)
    private Double deliveryLat;

    @Column(nullable = false)
    private Double deliveryLng;

    private String customerNote;

    private static final Set<OrderStatus> CANCELLABLE_STATUSES =
            Set.of(OrderStatus.PENDING, OrderStatus.CONFIRMED);

    public boolean isCancellable() {
        return CANCELLABLE_STATUSES.contains(this.status);
    }

    public boolean isAssignable() {
        return this.status == OrderStatus.READY_FOR_PICKUP && this.driver == null;
    }
}
