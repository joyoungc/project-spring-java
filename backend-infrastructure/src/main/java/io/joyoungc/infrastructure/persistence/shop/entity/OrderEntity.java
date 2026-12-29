package io.joyoungc.infrastructure.persistence.shop.entity;

import io.joyoungc.domain.model.order.OrderStatus;
import io.joyoungc.infrastructure.persistence.AuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/***
 * Created by Aiden Jeong on 2021.12.12
 */
@Entity
@Table(name = "orders")
@NoArgsConstructor
@Getter
@Setter
public class OrderEntity extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private MemberEntity member;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    private Long discountPrice;

    // orderItems 1:1

    public OrderEntity(MemberEntity member, ProductEntity product, Long discountPrice, LocalDateTime orderDate) {
        this.member = member;
        this.product = product;
        this.discountPrice = discountPrice;
        this.orderDate = orderDate;
    }

    // delivery 1:1

    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    public void updateOrder(OrderStatus status) {
        this.status = status;
    }

}
