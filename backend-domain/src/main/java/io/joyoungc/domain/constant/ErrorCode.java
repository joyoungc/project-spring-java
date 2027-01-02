package io.joyoungc.domain.constant;

import io.joyoungc.domain.enums.ErrorType;

/***
 * Created by Aiden Jeong on 2022.02.24
 *
 * 오류 코드는 enum으로 구현하며, 상수 이름이 그대로 API 응답의 code가 된다.
 */
public interface ErrorCode {

    /** enum 상수 이름 */
    String name();

    ErrorType getType();

    /** 사용자에게 보여줄 메시지 */
    String getMessage();

    default String getCode() {
        return name();
    }
}
