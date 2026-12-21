package com.workpulse.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMinutes;

    public JwtService(
            @Value("${workpulse.security.jwt-secret}") String secret,
            @Value("${workpulse.security.jwt-expiration-minutes:480}") long expirationMinutes) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expirationMinutes = expirationMinutes;
    }

    public String generateToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        Instant exp = now.plus(expirationMinutes, ChronoUnit.MINUTES);
        return Jwts.builder()
                .subject(user.userId().toString())
                .claim("tenantId", user.tenantId().toString())
                .claim("companyId", user.companyId() != null ? user.companyId().toString() : null)
                .claim("username", user.username())
                .claim("email", user.email())
                .claim("fullName", user.fullName())
                .claim("roleCode", user.roleCode())
                .claim("employeeId", user.employeeId() != null ? user.employeeId().toString() : null)
                .claim("clientId", user.clientId() != null ? user.clientId().toString() : null)
                .claim("vendorId", user.vendorId() != null ? user.vendorId().toString() : null)
                .claim("permissions", new ArrayList<>(user.permissions()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    @SuppressWarnings("unchecked")
    public AuthenticatedUser parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        UUID userId = UUID.fromString(claims.getSubject());
        UUID tenantId = UUID.fromString(claims.get("tenantId", String.class));
        String companyIdStr = claims.get("companyId", String.class);
        String employeeIdStr = claims.get("employeeId", String.class);
        String clientIdStr = claims.get("clientId", String.class);
        String vendorIdStr = claims.get("vendorId", String.class);
        List<String> permList = claims.get("permissions", List.class);
        return new AuthenticatedUser(
                userId,
                tenantId,
                companyIdStr != null ? UUID.fromString(companyIdStr) : null,
                claims.get("username", String.class),
                claims.get("email", String.class),
                claims.get("fullName", String.class),
                claims.get("roleCode", String.class),
                employeeIdStr != null ? UUID.fromString(employeeIdStr) : null,
                clientIdStr != null ? UUID.fromString(clientIdStr) : null,
                vendorIdStr != null ? UUID.fromString(vendorIdStr) : null,
                permList != null ? new HashSet<>(permList) : Set.of()
        );
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }
}
