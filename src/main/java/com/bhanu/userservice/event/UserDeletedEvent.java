package com.bhanu.userservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event published when a user is deleted.
 * Contains only the user ID and metadata — no personal data needed.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDeletedEvent {

    private UUID eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private UUID userId;
}
