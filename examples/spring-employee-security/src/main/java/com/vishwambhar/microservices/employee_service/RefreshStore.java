package com.vishwambhar.microservices.employee_service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

/** Disposable, single-process teaching store. No plaintext token retained. */
final class RefreshStore {
    record Grant(String subject, String refreshToken) {}
    private record Family(String subject, Instant expiresAt) {}
    private record Entry(UUID family, boolean consumed) {}
    static final class Rejected extends RuntimeException {}

    private final Clock clock;
    private final Duration lifetime;
    private final SecureRandom random = new SecureRandom();
    private final Map<UUID, Family> families = new HashMap<>();
    private final Map<String, Entry> entries = new HashMap<>();

    RefreshStore(Clock clock, Duration lifetime) {
        if (lifetime.isZero() || lifetime.isNegative()) throw new IllegalArgumentException();
        this.clock = clock;
        this.lifetime = lifetime;
    }

    synchronized Grant issue(String subject) {
        cleanup();
        UUID family = UUID.randomUUID();
        families.put(family, new Family(subject, clock.instant().plus(lifetime)));
        return replacement(family);
    }

    synchronized Grant rotate(String token) {
        cleanup();
        String digest = digest(token);
        Entry old = entries.get(digest);
        if (old == null || !families.containsKey(old.family())) throw new Rejected();
        if (old.consumed()) {
            families.remove(old.family()); // strict reuse policy; no transaction to roll this back
            cleanup();
            throw new Rejected();
        }
        entries.put(digest, new Entry(old.family(), true));
        return replacement(old.family());
    }

    synchronized void revoke(String token) {
        cleanup();
        Entry entry = entries.get(digest(token));
        if (entry != null) families.remove(entry.family());
        cleanup();
    }

    private Grant replacement(UUID family) {
        String token;
        String digest;
        do {
            byte[] bytes = new byte[32];
            random.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            digest = digest(token);
        } while (entries.containsKey(digest));
        entries.put(digest, new Entry(family, false));
        return new Grant(families.get(family).subject(), token);
    }

    private void cleanup() {
        Instant now = clock.instant();
        families.entrySet().removeIf(e -> !now.isBefore(e.getValue().expiresAt()));
        entries.entrySet().removeIf(e -> !families.containsKey(e.getValue().family()));
    }

    private static String digest(String token) {
        // 32-byte Base64URL without padding is 43 chars; reject other inputs.
        if (token == null || token.length() != 43 || !token.matches("[A-Za-z0-9_-]{43}"))
            throw new Rejected();
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
