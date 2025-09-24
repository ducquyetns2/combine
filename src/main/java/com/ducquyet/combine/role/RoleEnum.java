package com.ducquyet.combine.role;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum RoleEnum {
    USER("USER"), EDITOR("EDITOR"), ADMIN("ADMIN");
    RoleEnum(String name) {
    }
}
