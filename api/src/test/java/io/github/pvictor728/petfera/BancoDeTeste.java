package io.github.pvictor728.petfera;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
class BancoDeTeste {

    @Bean
    @ServiceConnection
    PostgreSQLContainer banco() {
        return new PostgreSQLContainer("postgres:17-alpine");
    }
}
