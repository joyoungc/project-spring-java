package io.joyoungc.infrastructure.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.joyoungc.infrastructure.client.httpapi.HttpApiClient;
import io.joyoungc.infrastructure.client.httpapi.HttpApiConfiguration;
import io.joyoungc.infrastructure.client.user.UserApiClient;
import io.joyoungc.infrastructure.client.user.UserApiConfiguration;
import io.joyoungc.infrastructure.constant.Profiles;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;

import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringJUnitConfig(initializers = ConfigDataApplicationContextInitializer.class,
        classes = {HttpApiConfiguration.class, UserApiConfiguration.class})
@ActiveProfiles(Profiles.TEST)
class HttpClientTimeoutTest {

    private static final int RESPONSE_DELAY_MILLIS = 3_000;

    private static final WireMockServer server = new WireMockServer(wireMockConfig().dynamicPort());

    @DynamicPropertySource
    static void clientProperties(DynamicPropertyRegistry registry) {
        server.start();
        server.stubFor(get(anyUrl()).willReturn(okJson("{}").withFixedDelay(RESPONSE_DELAY_MILLIS)));
        registry.add("client.http-api.endpoint", server::baseUrl);
        registry.add("client.http-api.read-timeout", () -> 1);
        registry.add("client.user-api.endpoint", server::baseUrl);
        registry.add("client.user-api.read-timeout", () -> 1);
    }

    @AfterAll
    static void stopServer() {
        server.stop();
    }

    @Autowired
    HttpApiClient httpApiClient;

    @Autowired
    UserApiClient userApiClient;

    @Test
    void httpApiClient_applies_read_timeout() {
        assertThatThrownBy(() -> httpApiClient.get("activity"))
                .isInstanceOf(ResourceAccessException.class)
                .hasCauseInstanceOf(SocketTimeoutException.class);
    }

    @Test
    void userApiClient_applies_read_timeout() {
        assertThatThrownBy(() -> userApiClient.getUser("ko_KR", 1))
                .isInstanceOf(ResourceAccessException.class)
                .hasCauseInstanceOf(SocketTimeoutException.class);
    }
}
