package com.bhanu.userservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event published when a user is updated.
 * Does not contain password or any sensitive security information.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdatedEvent {

    private UUID eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private UUID userId;
    private String email;
    private String name;
    private String role;
}
