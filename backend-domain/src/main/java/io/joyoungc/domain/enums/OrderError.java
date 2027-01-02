package io.joyoungc.domain.enums;

import io.joyoungc.domain.constant.ErrorCode;

public enum OrderError implements ErrorCode {

    ORDER_NOT_FOUND(ErrorType.NOT_FOUND, "주문을 찾을 수 없습니다.");

    private final ErrorType type;
    private final String message;

    OrderError(ErrorType type, String message) {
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
