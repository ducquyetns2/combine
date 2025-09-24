package com.ducquyet.combine.auth.responseDto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RegistrationResponse {
    private String message;
    private String username;
    private String email;
    private LocalDateTime activeExpiration;
    private String createMessage(String email) {
        return "Create account successfully.Please check your email: "+email+" to activate your account";
    }
    public void setMessage(String email) {
        this.message=createMessage(email);
    }
}
