package io.joyoungc.infrastructure.persistence.configuration;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties primaryDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource primaryDataSource(@Qualifier("primaryDataSourceProperties") DataSourceProperties prop) {
        HikariDataSource dataSource = prop.initializeDataSourceBuilder().type(HikariDataSource.class).build();
        // CURRENT_TIMESTAMP 같은 DB 함수도 DB 서버 설정과 관계없이 한국 시간을 쓰게 한다
        dataSource.setConnectionInitSql("SET time_zone = '+09:00'");
        return dataSource;
    }
}
