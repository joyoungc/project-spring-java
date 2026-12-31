package io.joyoungc.api.common.exception;

import io.joyoungc.api.BaseServerApiIntegrationTest;
import io.joyoungc.domain.enums.ResponseCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest extends BaseServerApiIntegrationTest {

    @Test
    void malformed_json_returns_400() {
        RestTestClient.ResponseSpec response = restTestClient.post().uri("/api/members")
                .contentType(MediaType.APPLICATION_JSON).body("{bad")
                .exchange();

        assertFailed(response, HttpStatus.BAD_REQUEST);
    }

    @Test
    void non_numeric_id_returns_400() {
        assertFailed(restTestClient.get().uri("/api/members/abc").exchange(), HttpStatus.BAD_REQUEST);
    }

    @Test
    void missing_required_parameter_returns_400() {
        assertFailed(restTestClient.get().uri("/api/orders").exchange(), HttpStatus.BAD_REQUEST);
    }

    @Test
    void unknown_url_returns_404() {
        assertFailed(restTestClient.get().uri("/api/unknown").exchange(), HttpStatus.NOT_FOUND);
    }

    @Test
    void unsupported_method_returns_405_with_allow_header() {
        RestTestClient.ResponseSpec response = restTestClient.delete().uri("/api/members/1").exchange();

        assertFailed(response, HttpStatus.METHOD_NOT_ALLOWED);
        response.expectHeader().value(HttpHeaders.ALLOW, allow -> assertThat(allow).contains("GET"));
    }

    @Test
    void unsupported_media_type_returns_415() {
        RestTestClient.ResponseSpec response = restTestClient.post().uri("/api/members")
                .contentType(MediaType.TEXT_PLAIN).body("text")
                .exchange();

        assertFailed(response, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    private void assertFailed(RestTestClient.ResponseSpec response, HttpStatus status) {
        response.expectStatus().isEqualTo(status)
                .expectBody().jsonPath("$.code").isEqualTo(ResponseCode.FAILED.getCode());
    }
}
