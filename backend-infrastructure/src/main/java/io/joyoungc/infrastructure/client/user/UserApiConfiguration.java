package io.joyoungc.infrastructure.client.user;

import io.joyoungc.infrastructure.client.ClientRequestFactories;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.time.Duration;

@Slf4j
@Configuration
@EnableConfigurationProperties(UserApiProperties.class)
@RequiredArgsConstructor
public class UserApiConfiguration {

    private final UserApiProperties properties;

    /**
     * RestClient for Sample API
     *
     * @return
     */
    @Bean
    public UserApiClient userApiClient() {
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.getEndpoint())
                .requestFactory(ClientRequestFactories.withTimeouts(
                        Duration.ofSeconds(properties.getConnectionTimeout()),
                        Duration.ofSeconds(properties.getReadTimeout())))
                .defaultHeaders(headers -> {
                    headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                })
                .build();

        HttpServiceProxyFactory httpServiceProxyFactory =
                HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient)).build();

        return httpServiceProxyFactory.createClient(UserApiClient.class);
    }

}
