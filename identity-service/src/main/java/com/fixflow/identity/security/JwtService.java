package com.fixflow.identity.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

/**
 * Service responsible for generating, parsing, and validating JSON Web Tokens (JWT)
 * using HMAC-SHA256 (HS256) signature algorithm according to JJWT 0.12.6 specifications.
 */
@Slf4j
@Service
public class JwtService {

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_ROLES = "roles";
    private static final int MIN_KEY_BYTES = 32; // 256 bits required for HS256

    private static final Set<String> RESERVED_CLAIMS = Set.of(
            CLAIM_USER_ID,
            "id",
            CLAIM_ROLES,
            "authorities",
            Claims.SUBJECT,
            Claims.EXPIRATION,
            Claims.ISSUED_AT,
            Claims.NOT_BEFORE,
            Claims.ISSUER,
            Claims.AUDIENCE,
            Claims.ID
    );

    private final String secret;
    private final long expiration;
    private final SecretKey signingKey;
    private final JwtParser jwtParser;

    @Autowired
    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration:86400000}") long expiration) {
        if (expiration <= 0) {
            throw new IllegalArgumentException("JWT expiration duration must be greater than zero");
        }
        this.secret = secret;
        this.expiration = expiration;
        this.signingKey = initSigningKey(secret);
        this.jwtParser = Jwts.parser().verifyWith(this.signingKey).build();
    }

    public JwtService(String secret) {
        this(secret, 86400000L);
    }

    /**
     * Initializes and validates the HMAC-SHA256 SecretKey from the configured secret.
     * Requires explicit Base64 decoding with a minimum 256-bit (32 bytes) key requirement for HS256.
     *
     * @param secretKey Base64-encoded secret key
     * @return configured SecretKey
     */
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
     * Determines whether a given claim name matches any reserved security claim.
     *
     * @param claimName name of the claim to test
     * @return true if the claim is reserved, false otherwise
     */
    private boolean isReservedClaim(String claimName) {
        if (claimName == null) {
            return false;
        }
        return RESERVED_CLAIMS.stream().anyMatch(rc -> rc.equalsIgnoreCase(claimName));
    }

    /**
     * Generates a JWT token for the given CustomUserDetails with default expiration.
     * Includes user ID and roles as claims, and email as the subject.
     *
     * @param userDetails CustomUserDetails principal
     * @return compact signed JWT string
     */
    public String generateToken(CustomUserDetails userDetails) {
        return generateToken(Collections.emptyMap(), userDetails, this.expiration);
    }

    /**
     * Generates a JWT token for the given CustomUserDetails with additional custom claims.
     *
     * @param extraClaims map of additional claims to embed
     * @param userDetails CustomUserDetails principal
     * @return compact signed JWT string
     */
    public String generateToken(Map<String, Object> extraClaims, CustomUserDetails userDetails) {
        return generateToken(extraClaims, userDetails, this.expiration);
    }

    /**
     * Generates a JWT token for the given CustomUserDetails with additional claims and custom expiration duration.
     *
     * @param extraClaims map of additional claims to embed
     * @param userDetails CustomUserDetails principal
     * @param expirationMillis custom expiration duration in milliseconds
     * @return compact signed JWT string
     */
    public String generateToken(Map<String, Object> extraClaims, CustomUserDetails userDetails, long expirationMillis) {
        Objects.requireNonNull(userDetails, "UserDetails cannot be null");
        if (expirationMillis <= 0) {
            throw new IllegalArgumentException("JWT expiration duration must be greater than zero");
        }
        if (userDetails.getUsername() == null || userDetails.getUsername().isBlank()) {
            throw new IllegalArgumentException("User email/username cannot be null or blank");
        }

        Map<String, Object> claims = new HashMap<>();
        if (extraClaims != null && !extraClaims.isEmpty()) {
            extraClaims.forEach((key, value) -> {
                if (key != null && !isReservedClaim(key)) {
                    claims.put(key, value);
                }
            });
        }

        // Include user ID as a claim
        if (userDetails.getId() != null) {
            claims.put(CLAIM_USER_ID, userDetails.getId());
        }

        // Include user authorities/roles as a claim
        if (userDetails.getAuthorities() != null && !userDetails.getAuthorities().isEmpty()) {
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();
            claims.put(CLAIM_ROLES, roles);
        }

        long nowMillis = System.currentTimeMillis();
        Date issuedAt = new Date(nowMillis);
        Date expirationDate = new Date(nowMillis + expirationMillis);

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(issuedAt)
                .expiration(expirationDate)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Generates a JWT token for a general Spring Security UserDetails principal.
     * If the principal is an instance of CustomUserDetails, user ID is extracted automatically.
     *
     * @param userDetails Spring Security UserDetails principal
     * @return compact signed JWT string
     */
    public String generateToken(UserDetails userDetails) {
        if (userDetails instanceof CustomUserDetails customUserDetails) {
            return generateToken(customUserDetails);
        }
        return generateToken(Collections.emptyMap(), userDetails, this.expiration);
    }

    /**
     * Generates a JWT token for a general Spring Security UserDetails with custom claims and expiration.
     *
     * @param extraClaims map of additional claims to embed
     * @param userDetails Spring Security UserDetails principal
     * @param expirationMillis custom expiration duration in milliseconds
     * @return compact signed JWT string
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails, long expirationMillis) {
        Objects.requireNonNull(userDetails, "UserDetails cannot be null");
        if (expirationMillis <= 0) {
            throw new IllegalArgumentException("JWT expiration duration must be greater than zero");
        }
        if (userDetails instanceof CustomUserDetails customUserDetails) {
            return generateToken(extraClaims, customUserDetails, expirationMillis);
        }

        if (userDetails.getUsername() == null || userDetails.getUsername().isBlank()) {
            throw new IllegalArgumentException("User email/username cannot be null or blank");
        }

        Map<String, Object> claims = new HashMap<>();
        if (extraClaims != null && !extraClaims.isEmpty()) {
            extraClaims.forEach((key, value) -> {
                if (key != null && !isReservedClaim(key)) {
                    claims.put(key, value);
                }
            });
        }

        if (userDetails.getAuthorities() != null && !userDetails.getAuthorities().isEmpty()) {
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();
            claims.put(CLAIM_ROLES, roles);
        }

        long nowMillis = System.currentTimeMillis();
        Date issuedAt = new Date(nowMillis);
        Date expirationDate = new Date(nowMillis + expirationMillis);

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(issuedAt)
                .expiration(expirationDate)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Extracts a specific claim from the token using a claims resolver function.
     *
     * @param token JWT token string
     * @param claimsResolver function to resolve the claim
     * @param <T> claim return type
     * @return resolved claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extracts all claims from the JWT token.
     *
     * @param token JWT token string
     * @return Claims payload
     */
    public Claims extractAllClaims(String token) {
        return jwtParser.parseSignedClaims(token).getPayload();
    }

    /**
     * Extracts the subject (username/email) from the token.
     *
     * @param token JWT token string
     * @return username / email
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the email from the token (alias for extractUsername).
     *
     * @param token JWT token string
     * @return email address
     */
    public String extractEmail(String token) {
        return extractUsername(token);
    }

    /**
     * Extracts the user ID from the token claims.
     * Supports Long, Integer, and numeric String formats safely.
     *
     * @param token JWT token string
     * @return user ID as Long, or null if not present
     */
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> {
            Object userIdObj = claims.get(CLAIM_USER_ID);
            if (userIdObj == null) {
                userIdObj = claims.get("id");
            }
            if (userIdObj == null) {
                return null;
            }
            if (userIdObj instanceof Number number) {
                return number.longValue();
            }
            try {
                return Long.parseLong(userIdObj.toString());
            } catch (NumberFormatException e) {
                log.warn("Failed to parse userId claim as Long: invalid numeric format");
                return null;
            }
        });
    }

    /**
     * Extracts the list of assigned roles from the token claims.
     *
     * @param token JWT token string
     * @return list of role authority strings
     */
    public List<String> extractRoles(String token) {
        return extractClaim(token, claims -> {
            Object rolesObj = claims.get(CLAIM_ROLES);
            if (rolesObj == null) {
                rolesObj = claims.get("authorities");
            }
            if (rolesObj instanceof List<?> list) {
                return list.stream().map(Object::toString).toList();
            }
            return Collections.emptyList();
        });
    }

    /**
     * Extracts the expiration Date from the token.
     *
     * @param token JWT token string
     * @return expiration Date
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extracts the expiration Date from the token (alias for extractExpiration).
     *
     * @param token JWT token string
     * @return expiration Date
     */
    public Date extractExpirationDate(String token) {
        return extractExpiration(token);
    }

    /**
     * Extracts the issued-at Date from the token.
     *
     * @param token JWT token string
     * @return issued-at Date
     */
    public Date extractIssuedAt(String token) {
        return extractClaim(token, Claims::getIssuedAt);
    }

    /**
     * Checks if the given token has expired.
     *
     * @param token JWT token string
     * @return true if expired, false otherwise
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expirationDate = extractExpiration(token);
            return expirationDate.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (Exception e) {
            log.warn("Token expiration check failed");
            return true;
        }
    }

    /**
     * Validates the token against a given UserDetails.
     * Verifies that the username matches and the token is not expired.
     *
     * @param token JWT token string
     * @param userDetails UserDetails principal to validate against
     * @return true if valid for the user, false otherwise
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        if (token == null || userDetails == null) {
            return false;
        }
        try {
            final String username = extractUsername(token);
            return username != null
                    && username.equalsIgnoreCase(userDetails.getUsername())
                    && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Token validation against UserDetails failed");
            return false;
        }
    }

    /**
     * Validates the token's signature, structure, and expiration safely.
     * Handles malformed, expired, unsupported, or invalid tokens without throwing exceptions.
     * Never logs the token content.
     *
     * @param token JWT token string
     * @return true if token is valid and active, false otherwise
     */
    public boolean validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            log.warn("JWT validation failed: token is null or empty");
            return false;
        }

        try {
            extractAllClaims(token);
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
            log.warn("JWT validation failed: token argument is invalid");
        } catch (JwtException e) {
            log.warn("JWT validation failed: invalid token");
        }

        return false;
    }

    /**
     * Returns the configured token expiration duration in milliseconds.
     *
     * @return expiration duration in milliseconds
     */
    public long getExpiration() {
        return expiration;
    }
}
