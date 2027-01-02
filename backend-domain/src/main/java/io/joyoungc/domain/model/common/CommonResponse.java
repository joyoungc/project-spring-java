package io.joyoungc.domain.model.common;

import io.joyoungc.domain.constant.ErrorCode;
import io.joyoungc.domain.enums.ResponseCode;

/***
 * Created by Aiden Jeong on 2021.12.13
 */
public class CommonResponse {
    protected String code;
    protected String message;

    public CommonResponse() {}

    public CommonResponse(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static CommonResponse of(ResponseCode code, String message) {
        return new CommonResponse(code.getCode(), message);
    }

    public static CommonResponse of(ResponseCode code) {
        return new CommonResponse(code.getCode(), code.getMessage());
    }

    public static CommonResponse of(ErrorCode errorCode) {
        return new CommonResponse(errorCode.getCode(), errorCode.getMessage());
    }

    public static CommonResponse of(ErrorCode errorCode, String message) {
        return new CommonResponse(errorCode.getCode(), message);
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
