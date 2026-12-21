package com.fundoonotes.cache;

import java.time.Duration;
import java.util.Optional;

/*
Add Redis for token cache, OTP cache, and selected read caching.
*/
// Short-lived values: OTPs, verification tokens and logged out tokens.
// Redis is used when fundoo.store=redis, otherwise an in-memory map
public interface KeyValueStore {

    void save(String key, String value, Duration timeToLive);

    Optional<String> get(String key);

    boolean exists(String key);

    void delete(String key);
}
