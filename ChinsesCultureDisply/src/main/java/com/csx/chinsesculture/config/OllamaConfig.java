// OllamaConfig.java
package com.csx.chinsesculture.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ollama")
public class OllamaConfig {

    private String baseUrl = "http://localhost:11434";

    private String model = "qwen:4b";

    private Integer timeout = 120;

    private Integer maxRetries = 3;
}
