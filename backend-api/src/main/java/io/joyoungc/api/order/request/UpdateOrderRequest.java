package io.joyoungc.api.order.request;

import io.joyoungc.domain.model.order.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderRequest {
    @NotNull(message = "주문 상태는 필수입니다")
    private OrderStatus status;
}
