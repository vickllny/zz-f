package com.vickllny.zz.app.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.vickllny.zz.app.properties.JwtProperties;
import java.time.Instant;
import java.util.Date;
import org.springframework.stereotype.Component;

/**
 * JWT 工具类，负责生成与解析 token。
 */
@Component
public class JwtUtil {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_PHONE = "phone";

    private final JwtProperties jwtProperties;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtUtil(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.algorithm = Algorithm.HMAC256(jwtProperties.getSecret());
        this.verifier = JWT.require(this.algorithm).build();
    }

    public String generateToken(Long userId, String phone) {
        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(jwtProperties.getExpireSeconds());
        return JWT.create()
            .withIssuedAt(Date.from(now))
            .withExpiresAt(Date.from(expireAt))
            .withClaim(CLAIM_USER_ID, userId)
            .withClaim(CLAIM_PHONE, phone)
            .sign(algorithm);
    }

    public JwtPayload parseToken(String token) {
        DecodedJWT decodedJWT = verifier.verify(token);
        Long userId = decodedJWT.getClaim(CLAIM_USER_ID).asLong();
        String phone = decodedJWT.getClaim(CLAIM_PHONE).asString();
        return new JwtPayload(userId, phone);
    }

    public boolean isExpired(String token) {
        try {
            Date expiresAt = JWT.decode(token).getExpiresAt();
            return expiresAt == null || expiresAt.before(new Date());
        } catch (JWTVerificationException exception) {
            return true;
        }
    }

    public long getExpireSeconds() {
        return jwtProperties.getExpireSeconds();
    }
}
