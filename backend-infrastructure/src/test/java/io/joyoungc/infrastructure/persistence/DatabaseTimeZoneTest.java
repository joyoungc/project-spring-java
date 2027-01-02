package io.joyoungc.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseTimeZoneTest extends BaseJpaRepositoryTest {

    @Autowired
    EntityManager entityManager;

    @Test
    void database_functions_use_korea_time() {
        // 테스트용 MySQL 서버의 기본 시간대는 UTC이다
        Object offsetMinutes = entityManager
                .createNativeQuery("select timestampdiff(minute, utc_timestamp(), now())")
                .getSingleResult();

        assertThat(((Number) offsetMinutes).intValue()).isEqualTo(9 * 60);
    }
}
