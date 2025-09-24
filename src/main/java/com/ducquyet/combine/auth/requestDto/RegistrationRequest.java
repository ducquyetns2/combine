package com.ducquyet.combine.auth.requestDto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class RegistrationRequest {
    @Email
    private String email;

    @Column(unique = true, nullable = false)
    @Size(max = 50, min = 5)
    @NotEmpty(message = "username is empty")
    @NotBlank(message="username is blank")
    private String username;
    @Size(max = 50, min = 5)
    @NotNull
    private String password;
    @NotNull
    private MultipartFile avatar;
}

