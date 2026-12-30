package io.joyoungc.infrastructure.persistence.shop;


import io.joyoungc.application.exception.ApplicationException;
import io.joyoungc.domain.enums.CommonError;
import io.joyoungc.domain.model.order.Order;
import io.joyoungc.application.output.OrderRepositoryPort;
import io.joyoungc.infrastructure.persistence.configuration.PersistenceAdapter;
import io.joyoungc.infrastructure.persistence.shop.entity.OrderEntity;
import io.joyoungc.infrastructure.persistence.shop.mapper.OrderMapper;
import io.joyoungc.infrastructure.persistence.shop.repository.OrderJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@PersistenceAdapter
@RequiredArgsConstructor
public class OrderRepositoryPersistenceAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository orderJpaRepository;

    @Override
    public Order save(Order order) {
        OrderEntity orderEntity = OrderMapper.INSTANCE.toOrderEntity(order);
        OrderEntity save = orderJpaRepository.save(orderEntity);
        return OrderMapper.INSTANCE.toOrder(save);
    }

    @Override
    @Transactional
    public void update(Order order) {
        // 조회한 도메인 객체에는 member가 없으므로, 새 엔티티로 덮어쓰지 않고 영속 엔티티를 변경한다.
        findEntity(order.getId()).updateOrder(order.getStatus());
    }

    @Override
    public Order findById(Long orderId) {
        return OrderMapper.INSTANCE.toOrder(findEntity(orderId));
    }

    private OrderEntity findEntity(Long orderId) {
        return orderJpaRepository.findById(orderId)
                .orElseThrow(() -> new ApplicationException(CommonError.COMMON_NOT_FOUND));
    }
}
