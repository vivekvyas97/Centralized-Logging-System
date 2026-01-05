package com.logging.client.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "client")
@Data
public class ClientConfig {
    private LogCollector logCollector = new LogCollector();
    private String osType = "linux"; // linux or windows
    private String hostname = "localhost";
    private LogGeneration logGeneration = new LogGeneration();

    @Data
    public static class LogCollector {
        private String host = "localhost";
        private int port = 5140;
    }

    @Data
    public static class LogGeneration {
        private int intervalMs = 1500; // 1-2 seconds
        private boolean useTcp = true;
    }
}
