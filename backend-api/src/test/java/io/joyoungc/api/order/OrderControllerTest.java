package io.joyoungc.api.order;

import io.joyoungc.api.BaseServerApiIntegrationTest;
import io.joyoungc.api.order.request.CreateOrderRequest;
import io.joyoungc.api.order.response.OrderResponse;
import io.joyoungc.application.output.MemberRepositoryPort;
import io.joyoungc.application.output.OrderRepositoryPort;
import io.joyoungc.domain.model.member.Grade;
import io.joyoungc.domain.model.member.Member;
import io.joyoungc.domain.model.order.OrderStatus;
import io.joyoungc.domain.model.product.Product;
import io.joyoungc.application.output.ProductRepositoryPort;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/***
 * Created by Aiden Jeong on 2022.04.03
 */
class OrderControllerTest extends BaseServerApiIntegrationTest {

    @Autowired
    MemberRepositoryPort memberRepositoryPort;

    @Autowired
    ProductRepositoryPort productRepositoryPort;

    @Autowired
    OrderRepositoryPort orderRepositoryPort;

    private static final String API_ENDPOINT = "/api/orders";

    static Long memberId;
    static Long productId;

    // @BeforeEach
    private void init() {
        Member member = new Member();
        member.setName("이름");
        member.setGrade(Grade.VIP);
        memberId = memberRepositoryPort.save(member);
        productId = productRepositoryPort.save(new Product("상품", 10000L));
    }

    @Test
    @Order(1)
    void create_order() {
        init();
        CreateOrderRequest create = new CreateOrderRequest();
        create.setMemberId(memberId);
        create.setProductId(productId);
        create.setStatus(OrderStatus.ORDER);

        restTestClient.post().uri(API_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON).body(create)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @Order(2)
    void get_member_orders() {
        List<OrderResponse> list = getMemberOrders(memberId);

        assertThat(list).isNotEmpty().element(0).satisfies(
                c -> {
                    assertThat(c.getOrderId()).isNotNull();
                    assertThat(c.getProductName()).isEqualTo("상품");
                    assertThat(c.getDiscountPrice()).isNotNull();
                }
        );
    }

    @Test
    void create_order_saves_requested_status() {
        init();

        Long orderId = createOrder(Map.of("memberId", memberId, "productId", productId, "status", "CANCEL"));

        assertThat(orderRepositoryPort.findById(orderId).getStatus()).isEqualTo(OrderStatus.CANCEL);
    }

    @Test
    void create_order_without_status_defaults_to_order() {
        init();

        Long orderId = createOrder(Map.of("memberId", memberId, "productId", productId));

        assertThat(orderRepositoryPort.findById(orderId).getStatus()).isEqualTo(OrderStatus.ORDER);
    }

    @Test
    void same_product_can_be_ordered_more_than_once() {
        init();
        Map<String, Object> request = Map.of("memberId", memberId, "productId", productId);

        Long firstOrderId = createOrder(request);
        Long secondOrderId = createOrder(request);

        assertThat(secondOrderId).isNotEqualTo(firstOrderId);
    }

    @Test
    void update_order_saves_status_and_keeps_member() {
        init();
        Long orderId = createOrder(Map.of("memberId", memberId, "productId", productId, "status", "ORDER"));

        updateOrder(orderId, Map.of("status", "CANCEL")).expectStatus().isOk();

        assertThat(orderRepositoryPort.findById(orderId).getStatus()).isEqualTo(OrderStatus.CANCEL);

        List<OrderResponse> memberOrders = getMemberOrders(memberId);
        assertThat(memberOrders).extracting(OrderResponse::getOrderId).containsExactly(orderId);
    }

    @Test
    void update_order_without_status_returns_400() {
        updateOrder(1L, Map.of()).expectStatus().isBadRequest();
    }

    @Test
    void update_unknown_order_returns_404() {
        updateOrder(999999L, Map.of("status", "CANCEL")).expectStatus().isNotFound();
    }

    private Long createOrder(Map<String, Object> request) {
        Map<String, Object> response = restTestClient.post().uri(API_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON).body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .returnResult().getResponseBody();
        assertThat(response).containsKey("orderId");
        return ((Number) response.get("orderId")).longValue();
    }

    private RestTestClient.ResponseSpec updateOrder(Long orderId, Map<String, Object> request) {
        return restTestClient.patch().uri(API_ENDPOINT + "/{orderId}", orderId)
                .contentType(MediaType.APPLICATION_JSON).body(request)
                .exchange();
    }

    private List<OrderResponse> getMemberOrders(Long memberId) {
        return restTestClient.get().uri(API_ENDPOINT + "?memberId={memberId}", memberId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<OrderResponse>>() {
                })
                .returnResult().getResponseBody();
    }

}
