package com.bhanu.userservice.config;

import io.nats.client.Connection;
import io.nats.client.Nats;
import io.nats.client.Options;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

/**
 * NATS messaging configuration.
 * Creates a NATS {@link Connection} bean using the URL from application config.
 * Can be disabled via {@code nats.enabled=false} (useful in tests).
 */
@Configuration
@ConditionalOnProperty(name = "nats.enabled", havingValue = "true", matchIfMissing = true)
public class NatsConfig {

    private static final Logger log = LoggerFactory.getLogger(NatsConfig.class);

    @Value("${nats.url}")
    private String natsUrl;

    @Bean(destroyMethod = "close")
    public Connection natsConnection() throws IOException, InterruptedException {
        log.info("Connecting to NATS server at: {}", natsUrl);

        Options options = new Options.Builder()
                .server(natsUrl)
                .connectionName("user-service")
                .maxReconnects(-1)
                .reconnectWait(java.time.Duration.ofSeconds(2))
                .build();

        Connection connection = Nats.connect(options);
        log.info("Successfully connected to NATS server. Status: {}", connection.getStatus());
        return connection;
    }
}
