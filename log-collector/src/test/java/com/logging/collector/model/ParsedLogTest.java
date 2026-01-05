package com.logging.collector.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParsedLogTest {

    @Test
    void testJsonSerialization() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        ParsedLog log = ParsedLog.builder()
            .timestamp("2025-07-29T12:35:24Z")
            .eventCategory("login.audit")
            .eventSourceType("linux")
            .username("root")
            .hostname("aiops9242")
            .severity("INFO")
            .rawMessage("<86> aiops9242 sudo: session opened")
            .isBlacklisted(false)
            .sourceIp("192.168.1.50")
            .build();
        
        String json = mapper.writeValueAsString(log);
        
        assertTrue(json.contains("\"timestamp\""));
        assertTrue(json.contains("\"event.category\""));
        assertTrue(json.contains("\"event.source.type\""));
        assertTrue(json.contains("\"is.blacklisted\""));
        assertTrue(json.contains("\"raw.message\""));
    }

    @Test
    void testJsonDeserialization() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        String json = """
            {
                "timestamp": "2025-07-29T12:35:24Z",
                "event.category": "login.audit",
                "username": "root",
                "hostname": "aiops9242",
                "severity": "INFO",
                "raw.message": "<86> test",
                "is.blacklisted": true
            }
            """;
        
        ParsedLog log = mapper.readValue(json, ParsedLog.class);
        
        assertNotNull(log);
        assertEquals("login.audit", log.getEventCategory());
        assertEquals("root", log.getUsername());
        assertTrue(log.isBlacklisted());
    }
}
