package com.ducquyet.combine.token;

import com.ducquyet.combine.user.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class TokenMapper {
    public JwtToken toJwtToken(String jwt, User user, long expiration) {
        return JwtToken.builder()
                .isEnabled(true)
                .user(user)
                .createdAt(LocalDateTime.now())
                .expiration(LocalDateTime.now().plus(expiration, ChronoUnit.MILLIS))
                .jwt(jwt)
                .build();
    }
    public VerifyToken toVerifyToken(String verifyCode,long expiration,User user) {
        return VerifyToken.builder()
                .isEnabled(true)
                .user(user)
                .createdAt(LocalDateTime.now())
                .expiration(LocalDateTime.now().plus(expiration, ChronoUnit.MILLIS))
                .verifyCode(verifyCode)
                .build();
    }
}
