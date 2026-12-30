package io.joyoungc.application.output;

import io.joyoungc.domain.model.order.Order;

public interface OrderRepositoryPort {
    Order save(Order order);

    /**
     * 기존 주문의 변경 가능한 값(주문 상태)을 저장한다.
     */
    void update(Order order);

    Order findById(Long orderId);
}
