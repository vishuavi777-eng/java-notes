package com.vishwambhar.microservices.employee_service;

import java.time.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RefreshStoreCheck {
    static void check(boolean condition) {
        if (!condition) throw new AssertionError();
    }
    static void rejected(Runnable action) {
        try { action.run(); throw new AssertionError("Expected rejection"); }
        catch (RefreshStore.Rejected expected) {}
    }
    static final class MutableClock extends Clock {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        public Instant instant() { return now; }
    }
    public static void main(String[] args) throws Exception {
        MutableClock clock = new MutableClock();
        RefreshStore store = new RefreshStore(clock, Duration.ofHours(1));
        var first = store.issue("asha");
        var second = store.rotate(first.refreshToken());
        check(second.subject().equals("asha"));
        check(!first.refreshToken().equals(second.refreshToken()));
        rejected(() -> store.rotate(first.refreshToken()));
        rejected(() -> store.rotate(second.refreshToken()));
        var logout = store.issue("asha");
        store.revoke(logout.refreshToken());
        rejected(() -> store.rotate(logout.refreshToken()));
        var expired = store.issue("asha");
        clock.now = clock.now.plusSeconds(3600);
        rejected(() -> store.rotate(expired.refreshToken()));
        rejected(() -> store.rotate("bad"));
        var race = store.issue("asha");
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger();
        var pool = Executors.newFixedThreadPool(2);
        try {
            Callable<String> attempt = () -> {
                start.await();
                try {
                    String token = store.rotate(race.refreshToken()).refreshToken();
                    successes.incrementAndGet();
                    return token;
                } catch (RefreshStore.Rejected ex) { return null; }
            };
            var a = pool.submit(attempt);
            var b = pool.submit(attempt);
            start.countDown();
            String aToken = a.get(5, TimeUnit.SECONDS);
            String bToken = b.get(5, TimeUnit.SECONDS);
            check(successes.get() == 1);
            String winner = aToken != null ? aToken : bToken;
            rejected(() -> store.rotate(winner));
        } finally { pool.shutdownNow(); }
        System.out.println("Refresh store checks passed: rotation, reuse, logout, expiry, malformed input, concurrency");
    }
}
