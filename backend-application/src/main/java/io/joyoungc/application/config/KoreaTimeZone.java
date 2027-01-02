package io.joyoungc.application.config;

import java.util.TimeZone;

/**
 * 서버의 시간대 설정과 관계없이 한국 시간으로 동작하게 한다.
 */
public final class KoreaTimeZone {

    public static final String ID = "Asia/Seoul";

    private KoreaTimeZone() {
    }

    /**
     * 애플리케이션을 시작하기 전에 호출한다.
     */
    public static void setAsDefault() {
        TimeZone.setDefault(TimeZone.getTimeZone(ID));
    }
}
