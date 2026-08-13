package com.bhanu.userservice.util;

/**
 * Shared application constants.
 * Centralizes API paths and NATS event subjects to avoid magic strings.
 */
public final class Constants {

    private Constants() {
        // Prevent instantiation
    }

    // ── API Paths ───────────────────────────────────────────────
    public static final String API_BASE = "/api/v1";
    public static final String AUTH_BASE = API_BASE + "/auth";
    public static final String USERS_BASE = API_BASE + "/users";

    // ── NATS Event Subjects ─────────────────────────────────────
    public static final String EVENT_USER_CREATED = "user.created";
    public static final String EVENT_USER_UPDATED = "user.updated";
    public static final String EVENT_USER_DELETED = "user.deleted";

    // ── Security ────────────────────────────────────────────────
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String AUTHORIZATION_HEADER = "Authorization";

    // ── Roles ───────────────────────────────────────────────────
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
}
