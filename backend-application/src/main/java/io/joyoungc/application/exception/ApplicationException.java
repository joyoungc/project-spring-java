package io.joyoungc.application.exception;

import io.joyoungc.domain.constant.ErrorCode;

/***
 * Created by Aiden Jeong on 2022.02.24
 */
public class ApplicationException extends RuntimeException {

    private final ErrorCode errorCode;

    public ApplicationException(ErrorCode errorCode) {
        super(errorCode.getCode());
        this.errorCode = errorCode;
    }

    /**
     * @param detail 로그에만 남기는 상세 내용. 응답에는 포함하지 않는다.
     */
    public ApplicationException(ErrorCode errorCode, String detail) {
        super(errorCode.getCode() + " " + detail);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
