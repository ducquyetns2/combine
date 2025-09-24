package com.ducquyet.combine.security;

import com.ducquyet.combine.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.security.core.userdetails.UserDetails;

import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

public interface JwtService {
    boolean isTokenValid(String token, UserDetails user);
    boolean isTokenExpired(String token);
    String generateToken(UserDetails user,long expiration);
    String generateToken(UserDetails user, Map<String,Object> extraClaims,long expiration);
    Claims extractAllClaims(String token);
    <T> T extractClaim(String token, Function<Claims,T> resolver);
    String extractUsername(String token);
    Date extractExpiration(String token);
}
