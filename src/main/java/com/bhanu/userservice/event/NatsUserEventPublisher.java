package com.bhanu.userservice.event;

import com.bhanu.userservice.entity.User;
import com.bhanu.userservice.util.Constants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.nats.client.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * NATS-based implementation of {@link UserEventPublisher}.
 * Publishes user domain events as JSON messages to NATS subjects.
 * <p>
 * Only instantiated when a NATS {@link Connection} bean is available
 * (i.e., when {@code nats.enabled=true}).
 * <p>
 * Events are published <strong>after</strong> the database transaction commits.
 * For this assignment, we use a straightforward publish-after-save approach.
 * In production, you would consider the Transactional Outbox pattern to
 * guarantee exactly-once delivery.
 */
@Component
@ConditionalOnBean(Connection.class)
public class NatsUserEventPublisher implements UserEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(NatsUserEventPublisher.class);

    private final Connection natsConnection;
    private final ObjectMapper objectMapper;

    public NatsUserEventPublisher(Connection natsConnection, ObjectMapper objectMapper) {
        this.natsConnection = natsConnection;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishUserCreated(User user) {
        UserCreatedEvent event = UserCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("USER_CREATED")
                .timestamp(LocalDateTime.now())
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .build();

        publish(Constants.EVENT_USER_CREATED, event);
    }

    @Override
    public void publishUserUpdated(User user) {
        UserUpdatedEvent event = UserUpdatedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("USER_UPDATED")
                .timestamp(LocalDateTime.now())
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .build();

        publish(Constants.EVENT_USER_UPDATED, event);
    }

    @Override
    public void publishUserDeleted(User user) {
        UserDeletedEvent event = UserDeletedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("USER_DELETED")
                .timestamp(LocalDateTime.now())
                .userId(user.getId())
                .build();

        publish(Constants.EVENT_USER_DELETED, event);
    }

    // ── Private Helpers ─────────────────────────────────────────

    private void publish(String subject, Object event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            natsConnection.publish(subject, json.getBytes(StandardCharsets.UTF_8));
            log.info("Published event to NATS subject [{}]: {}", subject, json);
        } catch (JsonProcessingException ex) {
            log.error("Failed to serialize event for subject [{}]: {}", subject, ex.getMessage());
        } catch (Exception ex) {
            log.error("Failed to publish event to NATS subject [{}]: {}", subject, ex.getMessage());
        }
    }
}
