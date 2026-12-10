package com.fixflow.complaint.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

/**
 * Stateless JWT validation and claim extraction service compatible with Identity Service.
 * Verifies HS256 signatures using JJWT 0.12.6 and a Base64-encoded secret (minimum 256 bits).
 */
@Slf4j
@Service
public class JwtService {

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_ID_FALLBACK = "id";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_AUTHORITIES_FALLBACK = "authorities";

    private static final String ROLE_PREFIX = "ROLE_";
    private static final int MIN_KEY_BYTES = 32; // 256 bits required for HS256
    private static final String EXPECTED_ALGORITHM = Jwts.SIG.HS256.getId();
    private static final Set<String> RECOGNIZED_ROLES = Set.of(
            "CUSTOMER",
            "TECHNICIAN",
            "MANAGER",
            "ADMIN"
    );

    private final SecretKey signingKey;
    private final JwtParser jwtParser;

    @Autowired
    public JwtService(@Value("${jwt.secret}") String secret) {
        this.signingKey = initSigningKey(secret);
        this.jwtParser = Jwts.parser().verifyWith(this.signingKey).build();
    }

    private SecretKey initSigningKey(String secretKey) {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalArgumentException("JWT secret cannot be null or empty");
        }

        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(secretKey);
        } catch (Exception e) {
            throw new IllegalArgumentException("JWT secret must be a valid Base64-encoded string", e);
        }

        if (keyBytes.length < MIN_KEY_BYTES) {
            throw new IllegalArgumentException(
                    "JWT secret key must be at least 256 bits (32 bytes) for HS256 algorithm");
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Parses, verifies the HS256 signature, and validates expiration of the JWT.
     *
     * @param token compact JWT string
     * @return verified Claims payload
     */
    public Claims extractAllClaims(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("JWT token must not be null or blank");
        }

        Jws<Claims> jws = jwtParser.parseSignedClaims(token);
        String algorithm = jws.getHeader() != null ? jws.getHeader().getAlgorithm() : null;
        if (!EXPECTED_ALGORITHM.equals(algorithm)) {
            throw new UnsupportedJwtException("Unsupported JWT signing algorithm");
        }

        Claims claims = jws.getPayload();
        Date expiration = claims.getExpiration();
        if (expiration == null || !expiration.after(new Date())) {
            throw new ExpiredJwtException(jws.getHeader(), claims, "JWT token is expired or missing expiration");
        }

        return claims;
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String extractSubject(String token) {
        Claims claims = extractAllClaims(token);
        return extractRequiredSubject(claims);
    }

    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return extractRequiredUserId(claims);
    }

    public List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token);
        return extractRawRoles(claims);
    }

    /**
     * Validates the JWT signature, algorithm, expiration, and required claims
     * (positive Long userId and nonblank subject). Never logs token contents.
     *
     * @param token compact JWT string
     * @return true if valid and contains required claims
     */
    public boolean validateToken(String token) {
        if (token == null || token.isBlank()) {
            log.warn("JWT validation failed: token is null or empty");
            return false;
        }

        try {
            Claims claims = extractAllClaims(token);
            extractRequiredSubject(claims);
            extractRequiredUserId(claims);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT validation failed: token has expired");
        } catch (MalformedJwtException e) {
            log.warn("JWT validation failed: token is malformed");
        } catch (SecurityException e) {
            log.warn("JWT validation failed: signature validation failed");
        } catch (UnsupportedJwtException e) {
            log.warn("JWT validation failed: unsupported token");
        } catch (IllegalArgumentException e) {
            log.warn("JWT validation failed: invalid token or missing required claims");
        } catch (JwtException e) {
            log.warn("JWT validation failed: invalid token");
        }

        return false;
    }

    /**
     * Parses, validates, and converts a JWT into an immutable {@link AuthenticatedUser}.
     *
     * @param token compact JWT string
     * @return validated AuthenticatedUser principal
     */
    public AuthenticatedUser parseAuthenticatedUser(String token) {
        Claims claims = extractAllClaims(token);
        String subject = extractRequiredSubject(claims);
        Long userId = extractRequiredUserId(claims);
        Set<GrantedAuthority> authorities = normalizeAuthorities(extractRawRoles(claims));
        return new AuthenticatedUser(userId, subject, authorities);
    }

    private String extractRequiredSubject(Claims claims) {
        String subject = claims.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("JWT subject claim is missing or blank");
        }
        return subject.trim();
    }

    private Long extractRequiredUserId(Claims claims) {
        Object userIdObj = claims.get(CLAIM_USER_ID);
        if (userIdObj == null) {
            userIdObj = claims.get(CLAIM_ID_FALLBACK);
        }
        if (userIdObj == null) {
            throw new IllegalArgumentException("JWT userId claim is missing");
        }

        Long userId = parsePositiveLong(userIdObj);
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("JWT userId claim must be a positive Long");
        }
        return userId;
    }

    private Long parsePositiveLong(Object value) {
        if (value instanceof Long l) {
            return l;
        }
        if (value instanceof Integer || value instanceof Short || value instanceof Byte) {
            return ((Number) value).longValue();
        }
        if (value instanceof BigInteger bigInt) {
            try {
                return bigInt.longValueExact();
            } catch (ArithmeticException e) {
                return null;
            }
        }
        if (value instanceof String str && !str.isBlank()) {
            try {
                return Long.parseLong(str.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private List<String> extractRawRoles(Claims claims) {
        Object rolesObj = claims.get(CLAIM_ROLES);
        if (rolesObj == null) {
            rolesObj = claims.get(CLAIM_AUTHORITIES_FALLBACK);
        }
        if (!(rolesObj instanceof Collection<?> collection)) {
            return Collections.emptyList();
        }
        List<String> roles = new ArrayList<>();
        for (Object item : collection) {
            if (item != null) {
                String text = item.toString().trim();
                if (!text.isEmpty()) {
                    roles.add(text);
                }
            }
        }
        return Collections.unmodifiableList(roles);
    }

    private Set<GrantedAuthority> normalizeAuthorities(Collection<String> rawRoles) {
        if (rawRoles == null || rawRoles.isEmpty()) {
            return Collections.emptySet();
        }
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        for (String rawRole : rawRoles) {
            if (rawRole == null || rawRole.isBlank()) {
                continue;
            }
            String normalized = rawRole.trim().toUpperCase(Locale.ROOT);
            String baseRole = normalized.startsWith(ROLE_PREFIX)
                    ? normalized.substring(ROLE_PREFIX.length())
                    : normalized;
            if (RECOGNIZED_ROLES.contains(baseRole)) {
                authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + baseRole));
            }
        }
        return Collections.unmodifiableSet(authorities);
    }
}
