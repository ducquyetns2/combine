package com.ducquyet.combine.filter;

import com.ducquyet.combine.exception.TokenNotValidException;
import com.ducquyet.combine.handler.ExceptionResponse;
import com.ducquyet.combine.security.JwtService;
import com.ducquyet.combine.token.JwtToken;
import com.ducquyet.combine.token.TokenRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.jsonwebtoken.ExpiredJwtException;
import io.micrometer.common.lang.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final TokenRepository tokenRepository;
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException,ExpiredJwtException {
        if (request.getServletPath().equals("/api/v1/auth")) {
            filterChain.doFilter(request, response);
        }
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
        String jwt = authHeader.substring(7);
        String extractedUsername = jwtService.extractUsername(jwt);
        // Check if token is not exist or not enabled
        Optional<JwtToken> jwtToken=tokenRepository.findByJwt(jwt);
        if(jwtToken.isEmpty() || !jwtToken.get().getIsEnabled()) {
            throw new TokenNotValidException("Token not enabled or not exist");
        }
        // Check if token is valid or user is not login
        if (extractedUsername != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(extractedUsername);
            if (!jwtService.isTokenValid(jwt, userDetails)) {
                throw new TokenNotValidException("Token not valid");
            }
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
            );
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);

        }
        filterChain.doFilter(request, response);
        } catch(ExpiredJwtException | TokenNotValidException jwtException) {
            handleJwtException(jwtException,response);
        }
    }
    private void handleJwtException(Exception exception, HttpServletResponse response) throws IOException {
        ExceptionResponse exceptionResponse=ExceptionResponse.builder()
                .time(LocalDateTime.now())
                .message(exception.getMessage())
                .businessDescription("Jwt token not valid")
                .build();
        ObjectMapper mapper=getObjectMapper();
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.getWriter().write(mapper.writeValueAsString(exceptionResponse));
    }
    private ObjectMapper getObjectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
