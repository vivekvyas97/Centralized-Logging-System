package com.logging.server.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogEntryTest {

    @Test
    void testGetService_LinuxLogin() {
        LogEntry log = LogEntry.builder()
            .eventSourceType("linux")
            .eventCategory("login.audit")
            .build();
        
        assertEquals("linux_login_audit", log.getService());
    }

    @Test
    void testGetService_WindowsLogout() {
        LogEntry log = LogEntry.builder()
            .eventSourceType("windows")
            .eventCategory("logout.audit")
            .build();
        
        assertEquals("windows_logout_audit", log.getService());
    }

    @Test
    void testGetLevel() {
        LogEntry log = LogEntry.builder()
            .severity("ERROR")
            .build();
        
        assertEquals("error", log.getLevel());
    }

    @Test
    void testJsonSerialization() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        LogEntry log = LogEntry.builder()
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
        assertTrue(json.contains("\"is.blacklisted\""));
    }

    @Test
    void testJsonDeserialization() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
        String json = """
            {
                "timestamp": "2025-07-29T12:35:24Z",
                "event.category": "login.audit",
                "event.source.type": "linux",
                "username": "root",
                "hostname": "aiops9242",
                "severity": "INFO",
                "raw.message": "<86> test",
                "is.blacklisted": true,
                "source.ip": "192.168.1.50"
            }
            """;
        
        LogEntry log = mapper.readValue(json, LogEntry.class);
        
        assertNotNull(log);
        assertEquals("login.audit", log.getEventCategory());
        assertEquals("linux", log.getEventSourceType());
        assertEquals("root", log.getUsername());
        assertTrue(log.isBlacklisted());
    }
}
