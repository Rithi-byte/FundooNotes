package com.fundoonotes.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// Reads the jwt.* group from application.yml into one object
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    private Secret secret = new Secret();
    private Expiration expiration = new Expiration();

    @Getter
    @Setter
    public static class Secret {
        // Base64 key, at least 256 bits
        private String key;
    }

    @Getter
    @Setter
    public static class Expiration {
        // Token lifetime in milliseconds
        private long ms;
    }
}
