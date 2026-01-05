package com.logging.collector.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashSet;
import java.util.Set;

@Configuration
@ConfigurationProperties(prefix = "collector")
@Data
public class CollectorConfig {
    private int tcpPort = 5140;
    private int udpPort = 5140;
    private String logServerUrl = "http://localhost:8080";
    private int workerPoolSize = 10;
    private int queueCapacity = 1000;
    private Blacklist blacklist = new Blacklist();

    @Data
    public static class Blacklist {
        private Set<String> usernames = new HashSet<>(Set.of("hacker", "malicious", "attacker"));
        private Set<String> ips = new HashSet<>(Set.of("192.168.1.100", "10.0.0.50"));
    }
}
