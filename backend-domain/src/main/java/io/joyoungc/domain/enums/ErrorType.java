package io.joyoungc.domain.enums;

/**
 * 오류의 성격. HTTP 상태 코드로 바꾸는 것은 API 모듈에서 담당한다.
 */
public enum ErrorType {
    INVALID_REQUEST,
    UNAUTHENTICATED,
    NOT_FOUND,
    INTERNAL
}
