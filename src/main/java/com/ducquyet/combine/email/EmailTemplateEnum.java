package com.ducquyet.combine.email;

import lombok.Getter;

@Getter
public enum EmailTemplateEnum {
    ACTIVATION_ACCOUNT("activationAccount.html","activation account with verify code");

    private final String htmlName;
    private final String description;
    EmailTemplateEnum(String htmlName, String description) {
        this.htmlName = htmlName;
        this.description = description;
    }
}
