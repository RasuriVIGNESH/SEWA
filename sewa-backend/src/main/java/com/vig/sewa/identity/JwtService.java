package com.vig.sewa.identity;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key; private final long expiryMs;
    public JwtService(@Value("${sewa.security.jwt-secret}") String secret, @Value("${sewa.security.jwt-expiry-ms}") long expiryMs) { if (secret == null || secret.length() < 32) throw new IllegalStateException("JWT secret must contain at least 32 characters"); this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expiryMs=expiryMs; }
    public String issue(String email) { Instant now=Instant.now(); return Jwts.builder().subject(email).issuedAt(Date.from(now)).expiration(Date.from(now.plusMillis(expiryMs))).signWith(key).compact(); }
    public String subject(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject(); }
}
