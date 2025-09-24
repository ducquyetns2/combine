package com.ducquyet.combine.token;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity(name = "jwtTokens")
@SuperBuilder
@Getter
@Setter
@DiscriminatorValue(value="jwtToken")
@NoArgsConstructor
public class JwtToken extends Token {
    private String jwt;
    private String refreshCode;
    private LocalDateTime refreshCodeExpiration;
}
