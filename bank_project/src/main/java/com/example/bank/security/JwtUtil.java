package com.example.bank.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.*;
import java.security.Key;
import java.util.stream.Collectors;

@Component
public class JwtUtil {
    private final Key key;
    public JwtUtil(@Value("${jwt.secret:changeit}") String secret) {
        this.key = Keys.hmacShaKeyFor(Arrays.copyOf(secret.getBytes(), 32));
    }
    public String generateToken(String username, List<String> roles) {
        return Jwts.builder()
                .setSubject(username)
                .claim("roles", roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+1000L*60*60*24))
                .signWith(key).compact();
    }
    public Jws<Claims> parse(String token){
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
    }
}
