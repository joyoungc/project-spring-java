package io.joyoungc.api.common.exception;

import io.joyoungc.application.exception.ApplicationException;
import io.joyoungc.domain.enums.CommonError;
import io.joyoungc.domain.model.common.CommonResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationExceptionHandlingTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void detail_is_not_exposed_in_response() {
        ResponseEntity<CommonResponse> response = handler.handleApplicationException(
                new ApplicationException(CommonError.INTERNAL_SERVER_ERROR, "db-host:3306 refused"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getCode()).isEqualTo("INTERNAL_SERVER_ERROR");
        assertThat(response.getBody().getMessage()).isEqualTo("서버 오류가 발생했습니다.");
    }

    @Test
    void unauthenticated_error_returns_401() {
        ResponseEntity<CommonResponse> response = handler.handleApplicationException(
                new ApplicationException(CommonError.UNAUTHENTICATED));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
