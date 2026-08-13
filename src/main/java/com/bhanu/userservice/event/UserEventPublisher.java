package com.bhanu.userservice.event;

import com.bhanu.userservice.entity.User;

/**
 * Abstraction for publishing user-related domain events.
 * <p>
 * The service layer depends on this interface, not on the NATS implementation.
 * This follows the Dependency Inversion Principle — the messaging transport
 * (NATS, Kafka, RabbitMQ, etc.) can be swapped without modifying business logic.
 */
public interface UserEventPublisher {

    /**
     * Publish a user-created event.
     */
    void publishUserCreated(User user);

    /**
     * Publish a user-updated event.
     */
    void publishUserUpdated(User user);

    /**
     * Publish a user-deleted event.
     */
    void publishUserDeleted(User user);
}
