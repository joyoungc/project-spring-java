package io.joyoungc.api.common.exception;

import io.joyoungc.api.BaseServerApiIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest extends BaseServerApiIntegrationTest {

    @Test
    void malformed_json_returns_400() {
        assertFailed(post("/api/members", MediaType.APPLICATION_JSON, "{bad"),
                HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "잘못된 요청입니다.");
    }

    @Test
    void non_numeric_id_returns_400() {
        assertFailed(get("/api/members/abc"), HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "잘못된 요청입니다.");
    }

    @Test
    void missing_required_parameter_returns_400() {
        assertFailed(get("/api/orders"), HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "잘못된 요청입니다.");
    }

    @Test
    void invalid_field_returns_400_with_field_message() {
        assertFailed(post("/api/members", MediaType.APPLICATION_JSON, """
                        {"name": "", "createdBy": "me"}
                        """),
                HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "name: 이름은 필수입니다");
    }

    @Test
    void unknown_resource_returns_404_with_its_own_code() {
        assertFailed(get("/api/members/999999"), HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "회원을 찾을 수 없습니다.");
        assertFailed(get("/api/products/999999"), HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "상품을 찾을 수 없습니다.");
        assertFailed(restTestClient.patch().uri("/api/orders/999999")
                        .contentType(MediaType.APPLICATION_JSON).body("""
                                {"status": "CANCEL"}
                                """)
                        .exchange(),
                HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "주문을 찾을 수 없습니다.");
    }

    @Test
    void unknown_url_returns_404() {
        assertFailed(get("/api/unknown"), HttpStatus.NOT_FOUND, "ENDPOINT_NOT_FOUND", "요청한 주소를 찾을 수 없습니다.");
    }

    @Test
    void unsupported_method_returns_405_with_allow_header() {
        RestTestClient.ResponseSpec response = restTestClient.delete().uri("/api/members/1").exchange();

        assertFailed(response, HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "지원하지 않는 요청 방식입니다.");
        response.expectHeader().value(HttpHeaders.ALLOW, allow -> assertThat(allow).contains("GET"));
    }

    @Test
    void unsupported_media_type_returns_415() {
        assertFailed(post("/api/members", MediaType.TEXT_PLAIN, "text"),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_MEDIA_TYPE", "지원하지 않는 데이터 형식입니다.");
    }

    @Test
    void error_is_json_even_when_client_does_not_accept_json() {
        assertFailed(restTestClient.get().uri("/api/members/999999").accept(MediaType.APPLICATION_XML).exchange(),
                HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "회원을 찾을 수 없습니다.");
        assertFailed(restTestClient.get().uri("/api/members").accept(MediaType.APPLICATION_XML).exchange(),
                HttpStatus.NOT_ACCEPTABLE, "INVALID_REQUEST", "잘못된 요청입니다.");
    }

    private RestTestClient.ResponseSpec get(String uri) {
        return restTestClient.get().uri(uri).exchange();
    }

    private RestTestClient.ResponseSpec post(String uri, MediaType contentType, String body) {
        return restTestClient.post().uri(uri).contentType(contentType).body(body).exchange();
    }

    private void assertFailed(RestTestClient.ResponseSpec response, HttpStatus status, String code, String message) {
        response.expectStatus().isEqualTo(status)
                .expectBody()
                .jsonPath("$.code").isEqualTo(code)
                .jsonPath("$.message").isEqualTo(message);
    }
}
