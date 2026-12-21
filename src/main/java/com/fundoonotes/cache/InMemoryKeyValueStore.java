package com.fundoonotes.cache;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Used when Redis is not running. Works the same way, but only inside this one application
@Component
@ConditionalOnProperty(name = "fundoo.store", havingValue = "memory", matchIfMissing = true)
public class InMemoryKeyValueStore implements KeyValueStore {

    private record Entry(String value, Instant expiresAt) {
        boolean expired() {
            return Instant.now().isAfter(expiresAt);
        }
    }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    @Override
    public void save(String key, String value, Duration timeToLive) {
        entries.put(key, new Entry(value, Instant.now().plus(timeToLive)));
    }

    @Override
    public Optional<String> get(String key) {
        Entry entry = entries.get(key);
        if (entry == null || entry.expired()) {
            entries.remove(key);
            return Optional.empty();
        }
        return Optional.of(entry.value());
    }

    @Override
    public boolean exists(String key) {
        return get(key).isPresent();
    }

    @Override
    public void delete(String key) {
        entries.remove(key);
    }

    // Removes expired entries every 10 minutes so the map does not grow forever
    @Scheduled(fixedDelay = 600_000)
    public void removeExpired() {
        entries.entrySet().removeIf(e -> e.getValue().expired());
    }
}
