package io.joyoungc.domain.enums;

import io.joyoungc.domain.constant.ErrorCode;

public enum MemberError implements ErrorCode {

    MEMBER_NOT_FOUND(ErrorType.NOT_FOUND, "회원을 찾을 수 없습니다.");

    private final ErrorType type;
    private final String message;

    MemberError(ErrorType type, String message) {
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
