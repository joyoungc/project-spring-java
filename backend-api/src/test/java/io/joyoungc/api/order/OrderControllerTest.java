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
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;
import java.util.Map;

import static io.joyoungc.api.TestUtils.createUrlWithPort;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/***
 * Created by Aiden Jeong on 2022.04.03
 */
class OrderControllerTest extends BaseServerApiIntegrationTest {

    @LocalServerPort
    private int port;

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
        String url = createUrlWithPort(API_ENDPOINT, port);
        CreateOrderRequest create = new CreateOrderRequest();
        create.setMemberId(memberId);
        create.setProductId(productId);
        create.setStatus(OrderStatus.ORDER);

        given().log().all()
                .contentType(ContentType.JSON)
                .body(create)
                .when().post(url)
                .then().log().body()
                .statusCode(200);
    }

    @Test
    @Order(2)
    void get_member_orders() {
        String url = createUrlWithPort(API_ENDPOINT, port) + "?memberId=" + memberId;

        // given
        Response response = given().log().all()
                // when
                .when().get(url)
                // then
                .then()
                .log().body()
                .statusCode(200)
                .extract().response();

        List<OrderResponse> list = response.jsonPath().getList(".", OrderResponse.class);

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

        given().contentType(ContentType.JSON)
                .body(Map.of("status", "CANCEL"))
                .when().patch(createUrlWithPort(API_ENDPOINT + "/" + orderId, port))
                .then().statusCode(200);

        assertThat(orderRepositoryPort.findById(orderId).getStatus()).isEqualTo(OrderStatus.CANCEL);

        List<OrderResponse> memberOrders = given()
                .when().get(createUrlWithPort(API_ENDPOINT, port) + "?memberId=" + memberId)
                .then().statusCode(200)
                .extract().jsonPath().getList(".", OrderResponse.class);
        assertThat(memberOrders).extracting(OrderResponse::getOrderId).containsExactly(orderId);
    }

    @Test
    void update_order_without_status_returns_400() {
        given().contentType(ContentType.JSON)
                .body(Map.of())
                .when().patch(createUrlWithPort(API_ENDPOINT + "/1", port))
                .then().statusCode(400);
    }

    @Test
    void update_unknown_order_returns_404() {
        given().contentType(ContentType.JSON)
                .body(Map.of("status", "CANCEL"))
                .when().patch(createUrlWithPort(API_ENDPOINT + "/999999", port))
                .then().statusCode(404);
    }

    private Long createOrder(Map<String, Object> request) {
        return given().contentType(ContentType.JSON)
                .body(request)
                .when().post(createUrlWithPort(API_ENDPOINT, port))
                .then().statusCode(200)
                .extract().jsonPath().getLong("orderId");
    }

}
