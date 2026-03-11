package com.carl.onlinebookstore.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    //Calls the base64 string secretKey from application.properties
    @Value("${jwt.secret}")
    private String secretKey;

    //Calls the expiration from application.properties
    @Value("${jwt.expiration}")
    private Long expiration;

    //Used to convert Base64 String into a Cryptographic Key
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    //Creates the Jwt Token by setting subject owner, issue date, and expiration
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .subject(username)       // WHO the token belongs to
                .claim("role", role)
                .issuedAt(new Date())    // WHEN it was created
                .expiration(new Date(System.currentTimeMillis() + expiration)) // WHEN it expires
                .signWith(getSigningKey()) // SIGNS it with your secret key
                .compact();              // builds it into a String
    }

    //Extracts the username inside the token for validation
    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey()) // verify signature is valid
                .build()
                .parseSignedClaims(token)    // decode the token
                .getPayload()                // get the data inside
                .getSubject();               // get the username
    }

    // Add method to extract role from token
    public String extractRole(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }

    //Validates the token
    public boolean validateToken(String token, String username) {
        return extractUsername(token).equals(username)
                && !isTokenExpired(token);
    }

    //Simply checks if the token's expiration date is before the current time
    private boolean isTokenExpired(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration()   // gets expiration date from token
                .before(new Date()); // checks if it's before right now
    }

}
