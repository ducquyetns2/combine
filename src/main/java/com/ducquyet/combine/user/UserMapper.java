package com.ducquyet.combine.user;

import com.ducquyet.combine.auth.requestDto.AuthenticationRequest;
import com.ducquyet.combine.auth.requestDto.RegistrationRequest;
import com.ducquyet.combine.auth.responseDto.AuthenticationResponse;
import com.ducquyet.combine.auth.responseDto.RegistrationResponse;
import com.ducquyet.combine.exception.DataNotFoundException;
import com.ducquyet.combine.role.Role;
import com.ducquyet.combine.role.RoleEnum;
import com.ducquyet.combine.role.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserMapper {
    public User toUser(RegistrationRequest request) {
        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .build();
    }

    public UserRedis toUserRedis(User user) {
        return UserRedis.builder()
                .id(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .email(user.getEmail())
                .isEnabled(user.isEnabled())
                .roles(
                        user.getRoles().stream().map(role -> role.getRole().name())
                                .toList())
                .build();
    }

    public RegistrationResponse toRegistrationResponse(User user) {
        var registrationResponse = RegistrationResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
        registrationResponse.setMessage(user.getEmail());
        return registrationResponse;
    }
}
