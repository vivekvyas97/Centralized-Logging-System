package com.logging.collector.service;

import com.logging.collector.config.CollectorConfig;
import com.logging.collector.model.ParsedLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BlacklistServiceTest {
    private BlacklistService blacklistService;
    private CollectorConfig config;

    @BeforeEach
    void setUp() {
        config = new CollectorConfig();
        config.getBlacklist().setUsernames(Set.of("hacker", "malicious", "attacker"));
        config.getBlacklist().setIps(Set.of("192.168.1.100", "10.0.0.50"));
        blacklistService = new BlacklistService(config);
    }

    @Test
    void testBlacklistedUsername() {
        ParsedLog log = ParsedLog.builder()
            .username("hacker")
            .sourceIp("192.168.1.50")
            .build();
        
        blacklistService.enrichWithBlacklist(log);
        
        assertTrue(log.isBlacklisted());
    }

    @Test
    void testBlacklistedIp() {
        ParsedLog log = ParsedLog.builder()
            .username("john")
            .sourceIp("192.168.1.100")
            .build();
        
        blacklistService.enrichWithBlacklist(log);
        
        assertTrue(log.isBlacklisted());
    }

    @Test
    void testNotBlacklisted() {
        ParsedLog log = ParsedLog.builder()
            .username("john")
            .sourceIp("192.168.1.50")
            .build();
        
        blacklistService.enrichWithBlacklist(log);
        
        assertFalse(log.isBlacklisted());
    }

    @Test
    void testBlacklistedUsernameCaseInsensitive() {
        ParsedLog log = ParsedLog.builder()
            .username("HACKER")
            .build();
        
        blacklistService.enrichWithBlacklist(log);
        
        assertTrue(log.isBlacklisted());
    }

    @Test
    void testNullValues() {
        ParsedLog log = ParsedLog.builder()
            .username(null)
            .sourceIp(null)
            .build();
        
        blacklistService.enrichWithBlacklist(log);
        
        assertFalse(log.isBlacklisted());
    }
}
