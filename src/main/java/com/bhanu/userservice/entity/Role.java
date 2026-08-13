package com.bhanu.userservice.entity;

/**
 * Roles available in the system.
 * Stored as a string in the database via {@code @Enumerated(EnumType.STRING)}.
 */
public enum Role {
    USER,
    ADMIN
}
