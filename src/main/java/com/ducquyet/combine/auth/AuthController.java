package com.ducquyet.combine.auth;

import com.ducquyet.combine.auth.requestDto.AuthenticationRequest;
import com.ducquyet.combine.auth.requestDto.RegistrationRequest;
import com.ducquyet.combine.auth.responseDto.AuthenticationResponse;
import com.ducquyet.combine.auth.responseDto.RegistrationResponse;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final RedisTemplate<String,Object> redisTemplate;
    @PostMapping("/login")
    ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }
    @GetMapping("/success")
    ResponseEntity<String> login() {
        return ResponseEntity.ok("Login successfully");
    }
    @PostMapping(value = "/register",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<RegistrationResponse> register(@Valid @ModelAttribute RegistrationRequest request) throws MessagingException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(request));
    }
    @GetMapping("/activate/{verifyCode}")
    ResponseEntity<String> activateAccount(@PathVariable String verifyCode) {
        return ResponseEntity.ok(authService.activateAccount(verifyCode));
    }
    @PostMapping(value = "/refreshToken")
    ResponseEntity<AuthenticationResponse> refreshToken(@RequestBody String refreshCode) throws MessagingException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(authService.refreshToken(refreshCode));
    }
    @GetMapping("/redis")
    ResponseEntity<Object> getDataFromRedis() {
        redisTemplate.opsForValue().set("name1","ducquyetsss2");
        return ResponseEntity.ok(redisTemplate.opsForValue().get("name2"));
    }
}
