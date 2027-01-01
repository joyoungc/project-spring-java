package io.joyoungc.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 설정 오류로 MySQL 테스트가 H2에서 실행되는 것을 막는다.
 */
class DatabaseProductTest extends BaseJpaRepositoryTest {

    @Autowired
    DataSource dataSource;

    @Test
    void runs_on_expected_database() throws SQLException {
        String expected = System.getProperty("test.database", "H2");

        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo(expected);
        }
    }
}
