package io.joyoungc.infrastructure.client;

import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.http.client.ClientHttpRequestFactory;

import java.time.Duration;

public final class ClientRequestFactories {

    private ClientRequestFactories() {
    }

    /**
     * 연결(커넥션 풀 대기 포함) 및 읽기 타임아웃이 적용된 요청 팩토리를 생성한다.
     */
    public static ClientHttpRequestFactory withTimeouts(Duration connectionTimeout, Duration readTimeout) {
        return ClientHttpRequestFactoryBuilder.httpComponents()
                .withDefaultRequestConfigCustomizer(config ->
                        config.setConnectionRequestTimeout(Timeout.of(connectionTimeout)))
                .build(ClientHttpRequestFactorySettings.defaults()
                        .withTimeouts(connectionTimeout, readTimeout));
    }
}
