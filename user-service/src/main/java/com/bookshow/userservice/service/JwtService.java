package com.bookshow.userservice.service;

import com.bookshow.userservice.config.JwtProperties;
import com.bookshow.userservice.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtProperties.getSecretKey())
        );
    }
    public String generateAccessToken(User user) {

        return buildToken(
                user,
                jwtProperties.getAccessTokenExpiration(),
                "ACCESS"
        );
    }
    public String generateRefreshToken(User user) {

        return buildToken(
                user,
                jwtProperties.getRefreshTokenExpiration(),
                "REFRESH"
        );
    }
    private String buildToken(
            User user,
            long expiration,
            String tokenType
    ) {

        Date issuedAt = new Date();
        Date expirationDate = new Date(
                issuedAt.getTime() + expiration
        );

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", String.valueOf(user.getId()))
                .claim("tokenType", tokenType)
                .issuedAt(issuedAt)
                .expiration(expirationDate)
                .signWith(signingKey)
                .compact();
    }
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    public String extractUserId(String token) {
        return extractAllClaims(token)
                .get("userId", String.class);
    }
    public String extractTokenType(String token) {
        return extractAllClaims(token)
                .get("tokenType", String.class);
    }
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    public <T> T extractClaim(
            String token,
            Function<Claims, T> claimsResolver
    ) {

        Claims claims = extractAllClaims(token);

        return claimsResolver.apply(claims);
    }
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public boolean isAccessTokenValid(
            String token,
            String username
    ) {

        return extractUsername(token).equals(username)
                && "ACCESS".equals(extractTokenType(token))
                && !isTokenExpired(token);
    }
}
