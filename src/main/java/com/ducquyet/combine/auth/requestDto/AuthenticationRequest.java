package com.ducquyet.combine.auth.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class AuthenticationRequest {
    @NotEmpty(message = "username is empty")
    @NotBlank(message="username is blank")
    private String username;

    @NotEmpty(message = "password is empty")
    @NotBlank(message="password is blank")
    private String password;
}
