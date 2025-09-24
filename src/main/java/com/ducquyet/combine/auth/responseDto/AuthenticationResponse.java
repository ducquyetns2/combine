package com.ducquyet.combine.auth.responseDto;

import com.ducquyet.combine.token.JwtToken;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationResponse {
    public AuthenticationResponse(JwtToken jwtToken) {
        jwt=jwtToken.getJwt();
        refreshToken=jwtToken.getRefreshCode();
    }
    private String jwt;
    private String refreshToken;
}
