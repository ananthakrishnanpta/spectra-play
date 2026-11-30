package com.qshop.ecommerce.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.qshop.ecommerce.user.UserAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {

    private final Algorithm algorithm;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expirationMs = expirationMs;
    }

    public String issue(UserAccount user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer("spectrashop")
                .withSubject(user.getId().toString())
                .withIssuedAt(now)
                .withExpiresAt(now.plusMillis(expirationMs))
                .sign(algorithm);
    }

    public Long readUserId(String token) {
        DecodedJWT jwt = JWT.require(algorithm)
                .withIssuer("spectrashop")
                .build()
                .verify(token);
        return Long.valueOf(jwt.getSubject());
    }
}
