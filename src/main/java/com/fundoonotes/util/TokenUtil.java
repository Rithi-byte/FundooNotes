package com.fundoonotes.util;

import com.fundoonotes.config.JwtConfig;
import com.fundoonotes.exception.InvalidTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.fundoonotes.cache.KeyValueStore;

// Creates tokens at login and reads the user id back from the Authorization header
@Component
@RequiredArgsConstructor
public class TokenUtil {

    public static final String BLACKLIST_PREFIX = "blacklist:";

    private final JwtConfig jwtConfig;
    private final KeyValueStore keyValueStore;

    public String generateToken(Long userId) {
        Date now = new Date();
        return Jwts.builder()
                // Unique id, so two logins in the same second still get different tokens
                .id(UUID.randomUUID().toString())
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(new Date(now.getTime() + jwtConfig.getExpiration().getMs()))
                .signWith(signingKey())
                .compact();
    }

    // Accepts "Bearer <token>" or just the token
    public Long getUserId(String authorizationHeader) {
        String token = stripBearer(authorizationHeader);
        Claims claims = parse(token);
        if (keyValueStore.exists(BLACKLIST_PREFIX + token)) {
            throw new InvalidTokenException("This token was logged out, please login again");
        }
        return Long.valueOf(claims.getSubject());
    }

    // Milliseconds until the token expires (used to keep it in the blacklist only as long as needed)
    public long getRemainingMillis(String authorizationHeader) {
        Date expiration = parse(stripBearer(authorizationHeader)).getExpiration();
        return Math.max(0, expiration.getTime() - System.currentTimeMillis());
    }

    public String stripBearer(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new InvalidTokenException("Authorization header is missing");
        }
        String value = authorizationHeader.trim();
        return value.startsWith("Bearer ") ? value.substring(7).trim() : value;
    }

    // Checks the signature and expiry
    private Claims parse(String token) {
        try {
            return Jwts.parser().verifyWith(signingKey()).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid or expired token");
        }
    }

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtConfig.getSecret().getKey()));
    }
}
