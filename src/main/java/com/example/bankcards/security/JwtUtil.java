package com.example.bankcards.security;

import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.util.UserType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

@Service
public class JwtUtil {
    private final SecretKey secretKey;
    private final Long expirationTime;

    public JwtUtil(@Value("${jwt.secretKey}") String secretKey,
                   @Value("${jwt.expirationTime}") Long expirationTime) {
        this.secretKey = Keys.hmacShaKeyFor(secretKey.getBytes());
        this.expirationTime = expirationTime;
    }

    public String generateToken(UUID userId, UserType userType){
        return Jwts.builder()
                .setSubject(userId.toString())
                .claim("role", userType)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(secretKey)
                .compact();
    }

    public boolean validateToken(String token){
        try {
            Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        }
        catch (JwtException | IllegalArgumentException e){
            System.out.println("DEBUG: Token is expired");
            return false;
        }
    }

    public UserDTO extractUserDTOFromToken(String token){
        var tokenBody = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        UserDTO userDTO = new UserDTO();
        userDTO.setId(UUID.fromString(tokenBody.getSubject()));
        userDTO.setUserType(UserType.valueOf(tokenBody.get("role",String.class)));
        return userDTO;
    }

}
