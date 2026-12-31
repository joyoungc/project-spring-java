package io.joyoungc.infrastructure.cache;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.SerializationException;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Redis 서버 없이 캐시 값의 직렬화 형식만 검증한다.
 */
class RedisValueSerializerTest {

    private final SerializationPair<Object> serializer = new ServerCacheConfig(new ServerCacheProperties())
            .cacheConfiguration()
            .getValueSerializationPair();

    @Test
    void restores_original_type() {
        ServerCacheConfigTest.DummyObject value = new ServerCacheConfigTest.DummyObject();
        value.setName("name");
        value.setCreatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
        value.setList(new ArrayList<>(List.of("one", "two")));
        value.setMap(Map.of("int", 100));

        Object restored = serializer.read(serializer.write(value));

        assertThat(restored).isEqualTo(value);
    }

    @Test
    void rejects_types_outside_allowed_packages() {
        ByteBuffer json = ByteBuffer.wrap("""
                {"@class":"javax.swing.JEditorPane","page":"http://localhost"}
                """.getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> serializer.read(json)).isInstanceOf(SerializationException.class);
    }
}
