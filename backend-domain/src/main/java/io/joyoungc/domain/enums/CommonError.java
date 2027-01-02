package io.joyoungc.domain.enums;

import io.joyoungc.domain.constant.ErrorCode;

/***
 * Created by Aiden Jeong on 2022.02.24
 */
public enum CommonError implements ErrorCode {

    INTERNAL_SERVER_ERROR(ErrorType.INTERNAL, "서버 오류가 발생했습니다."),
    INVALID_REQUEST(ErrorType.INVALID_REQUEST, "잘못된 요청입니다."),
    VALIDATION_FAILED(ErrorType.INVALID_REQUEST, "입력값이 올바르지 않습니다."),
    METHOD_NOT_ALLOWED(ErrorType.INVALID_REQUEST, "지원하지 않는 요청 방식입니다."),
    UNSUPPORTED_MEDIA_TYPE(ErrorType.INVALID_REQUEST, "지원하지 않는 데이터 형식입니다."),
    UNAUTHENTICATED(ErrorType.UNAUTHENTICATED, "로그인이 필요합니다."),
    ENDPOINT_NOT_FOUND(ErrorType.NOT_FOUND, "요청한 주소를 찾을 수 없습니다.");

    private final ErrorType type;
    private final String message;

    CommonError(ErrorType type, String message) {
        this.type = type;
        this.message = message;
    }

    @Override
    public ErrorType getType() {
        return type;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
