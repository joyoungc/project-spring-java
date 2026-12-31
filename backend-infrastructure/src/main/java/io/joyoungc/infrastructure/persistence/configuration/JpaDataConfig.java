package io.joyoungc.infrastructure.persistence.configuration;

import com.p6spy.engine.spy.P6SpyOptions;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/***
 * Created by Aiden Jeong on 2021.09.22
 */
@Configuration
@EntityScan(basePackages = "io.joyoungc.infrastructure.persistence")
@EnableJpaRepositories(basePackages = "io.joyoungc.infrastructure.persistence")
@EnableJpaAuditing(modifyOnCreate = false)
public class JpaDataConfig {

    @PostConstruct
    public void setLogMessageFormat() {
        P6SpyOptions.getActiveInstance().setLogMessageFormat(P6SpySqlFormatter.class.getName());
    }

}
