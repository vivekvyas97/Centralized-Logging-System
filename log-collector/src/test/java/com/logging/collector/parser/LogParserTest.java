package com.logging.collector.parser;

import com.logging.collector.model.ParsedLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogParserTest {
    private LogParser logParser;

    @BeforeEach
    void setUp() {
        logParser = new LogParser();
    }

    @Test
    void testParseLinuxSshSuccess() {
        String rawLog = "<86> aiops9242 sshd[12345]: Accepted publickey for root from 192.168.1.50 port 45678 ssh2";
        
        ParsedLog parsed = logParser.parse(rawLog);
        
        assertNotNull(parsed);
        assertEquals("aiops9242", parsed.getHostname());
        assertEquals("root", parsed.getUsername());
        assertEquals("192.168.1.50", parsed.getSourceIp());
        assertEquals("login.audit", parsed.getEventCategory());
        assertEquals("linux", parsed.getEventSourceType());
        assertEquals("INFO", parsed.getSeverity());
        assertFalse(parsed.isBlacklisted());
    }

    @Test
    void testParseLinuxSshFailed() {
        String rawLog = "<38> server-01 sshd[12345]: Failed password for admin from 192.168.1.100 port 45678 ssh2";
        
        ParsedLog parsed = logParser.parse(rawLog);
        
        assertEquals("server-01", parsed.getHostname());
        assertEquals("admin", parsed.getUsername());
        assertEquals("192.168.1.100", parsed.getSourceIp());
        assertEquals("login.audit", parsed.getEventCategory());
        assertEquals("WARN", parsed.getSeverity());
    }

    @Test
    void testParseLinuxSudo() {
        String rawLog = "<86> aiops9242 sudo: pam_unix(sudo:session): session opened for user root(uid=0) by motadata(uid=1000)";
        
        ParsedLog parsed = logParser.parse(rawLog);
        
        assertEquals("aiops9242", parsed.getHostname());
        assertEquals("root", parsed.getUsername());
        assertEquals("login.audit", parsed.getEventCategory());
        assertEquals("linux", parsed.getEventSourceType());
    }

    @Test
    void testParseWindowsLoginSuccess() {
        String rawLog = "<134> WIN-EQ5V3RA5F7H Microsoft-Windows-Security-Auditing: 4624: An account was successfully logged on. Account Name: Motadata";
        
        ParsedLog parsed = logParser.parse(rawLog);
        
        assertEquals("WIN-EQ5V3RA5F7H", parsed.getHostname());
        assertEquals("Motadata", parsed.getUsername());
        assertEquals("login.audit", parsed.getEventCategory());
        assertEquals("windows", parsed.getEventSourceType());
    }

    @Test
    void testParseWindowsLoginFailed() {
        String rawLog = "<134> WIN-SERVER01 Microsoft-Windows-Security-Auditing: 4625: An account failed to log on. Account Name: Hacker";
        
        ParsedLog parsed = logParser.parse(rawLog);
        
        assertEquals("WIN-SERVER01", parsed.getHostname());
        assertEquals("Hacker", parsed.getUsername());
        assertEquals("login.audit", parsed.getEventCategory());
        assertEquals("WARN", parsed.getSeverity());
    }

    @Test
    void testParseWindowsLogout() {
        String rawLog = "<134> WIN-DESKTOP Microsoft-Windows-Security-Auditing: 4634: An account was logged off. Account Name: Alice";
        
        ParsedLog parsed = logParser.parse(rawLog);
        
        assertEquals("WIN-DESKTOP", parsed.getHostname());
        assertEquals("Alice", parsed.getUsername());
        assertEquals("logout.audit", parsed.getEventCategory());
    }

    @Test
    void testSeverityFromPriority() {
        String errorLog = "<3> hostname test error message";
        ParsedLog parsed = logParser.parse(errorLog);
        assertEquals("ERROR", parsed.getSeverity());

        String warnLog = "<4> hostname test warning message";
        parsed = logParser.parse(warnLog);
        assertEquals("WARN", parsed.getSeverity());

        String infoLog = "<6> hostname test info message";
        parsed = logParser.parse(infoLog);
        assertEquals("INFO", parsed.getSeverity());
    }
}
