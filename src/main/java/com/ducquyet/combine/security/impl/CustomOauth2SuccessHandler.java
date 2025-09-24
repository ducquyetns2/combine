package com.ducquyet.combine.security.impl;

import com.ducquyet.combine.auth.AuthService;
import com.ducquyet.combine.auth.responseDto.AuthenticationResponse;
import com.ducquyet.combine.token.JwtToken;
import com.ducquyet.combine.token.TokenMapper;
import com.ducquyet.combine.token.TokenRepository;
import com.ducquyet.combine.user.User;
import com.ducquyet.combine.user.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomOauth2SuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {
    private final UserRepository userRepository;
    private final AuthService authService;
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        User user = userRepository.findByProviderId(oAuth2User.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User account not exist"));
//        Generate and save jwt token
        SecurityContextHolder.getContext().setAuthentication(authentication);
        JwtToken token=authService.createAndSaveJwtToken(user);
        AuthenticationResponse authenticationResponse=new AuthenticationResponse(token);
        response.getWriter().write(getObjectMapper().writeValueAsString(authenticationResponse));
        response.setHeader("Authorization","Bearer "+ token);
    }

    private ObjectMapper getObjectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
