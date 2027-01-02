package io.joyoungc.api.order.request;


import io.joyoungc.domain.model.order.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderRequest {
    @NotNull(message = "회원 ID는 필수입니다")
    private Long memberId;
    @NotNull(message = "상품 ID는 필수입니다")
    private Long productId;
    private OrderStatus status;
}
