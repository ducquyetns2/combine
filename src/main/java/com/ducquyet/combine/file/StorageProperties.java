package com.ducquyet.combine.file;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
public class StorageProperties {
    private final String rootLocation="src/main/resources/static/uploads";
}
