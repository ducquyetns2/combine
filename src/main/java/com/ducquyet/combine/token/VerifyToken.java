package com.ducquyet.combine.token;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity(name = "verifyCodes")
@SuperBuilder
@Getter
@Setter
@DiscriminatorValue(value="verifyToken")
@NoArgsConstructor
public class VerifyToken extends Token {
    private String verifyCode;
    private LocalDateTime verifiedAt;
}
