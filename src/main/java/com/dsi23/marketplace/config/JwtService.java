package com.dsi23.marketplace.config;


import com.dsi23.entity.Utilisateur;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String genererToken(Utilisateur u) {
        return Jwts.builder()
            .setSubject(u.getId().toString())
            .claim("email", u.getEmail())
            .claim("role", u.getClass().getSimpleName().toUpperCase())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(getKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    public Claims parserToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getKey()).build()
            .parseClaimsJws(token).getBody();
    }

    public boolean estValide(String token) {
        try { parserToken(token); return true; }
        catch (JwtException e) { return false; }
    }
}