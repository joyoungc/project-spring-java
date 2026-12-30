package io.joyoungc.api.common.exception;

import io.joyoungc.api.BaseServerApiIntegrationTest;
import io.joyoungc.domain.enums.ResponseCode;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.joyoungc.api.TestUtils.createUrlWithPort;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

class GlobalExceptionHandlerTest extends BaseServerApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Test
    void malformed_json_returns_400() {
        given().contentType(ContentType.JSON).body("{bad")
                .when().post(createUrlWithPort("/api/members", port))
                .then().statusCode(400)
                .body("code", equalTo(ResponseCode.FAILED.getCode()));
    }

    @Test
    void non_numeric_id_returns_400() {
        given().when().get(createUrlWithPort("/api/members/abc", port))
                .then().statusCode(400)
                .body("code", equalTo(ResponseCode.FAILED.getCode()));
    }

    @Test
    void missing_required_parameter_returns_400() {
        given().when().get(createUrlWithPort("/api/orders", port))
                .then().statusCode(400)
                .body("code", equalTo(ResponseCode.FAILED.getCode()));
    }

    @Test
    void unknown_url_returns_404() {
        given().when().get(createUrlWithPort("/api/unknown", port))
                .then().statusCode(404)
                .body("code", equalTo(ResponseCode.FAILED.getCode()));
    }

    @Test
    void unsupported_method_returns_405_with_allow_header() {
        given().when().delete(createUrlWithPort("/api/members/1", port))
                .then().statusCode(405)
                .header("Allow", containsString("GET"))
                .body("code", equalTo(ResponseCode.FAILED.getCode()));
    }

    @Test
    void unsupported_media_type_returns_415() {
        given().contentType(ContentType.TEXT).body("text")
                .when().post(createUrlWithPort("/api/members", port))
                .then().statusCode(415)
                .body("code", equalTo(ResponseCode.FAILED.getCode()));
    }
}
