package com.logging.collector.service;

import com.logging.collector.config.CollectorConfig;
import com.logging.collector.model.ParsedLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BlacklistService {
    private final CollectorConfig config;

    public BlacklistService(CollectorConfig config) {
        this.config = config;
    }

    public void enrichWithBlacklist(ParsedLog parsedLog) {
        boolean isBlacklisted = false;
        
        // Check username
        if (parsedLog.getUsername() != null && 
            config.getBlacklist().getUsernames().contains(parsedLog.getUsername().toLowerCase())) {
            isBlacklisted = true;
            log.info("Username {} is blacklisted", parsedLog.getUsername());
        }
        
        // Check IP
        if (parsedLog.getSourceIp() != null && 
            config.getBlacklist().getIps().contains(parsedLog.getSourceIp())) {
            isBlacklisted = true;
            log.info("IP {} is blacklisted", parsedLog.getSourceIp());
        }
        
        parsedLog.setBlacklisted(isBlacklisted);
    }
}
