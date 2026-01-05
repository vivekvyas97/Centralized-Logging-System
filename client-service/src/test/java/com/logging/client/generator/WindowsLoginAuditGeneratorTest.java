package com.logging.client.generator;

import com.logging.client.generator.windows.WindowsLoginAuditGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WindowsLoginAuditGeneratorTest {

    @Test
    void testGenerateLog() {
        WindowsLoginAuditGenerator generator = new WindowsLoginAuditGenerator();
        String log = generator.generateLog();
        
        assertNotNull(log);
        assertFalse(log.isEmpty());
        assertTrue(log.contains("<134>"));
        assertTrue(log.contains("Microsoft-Windows-Security-Auditing"));
    }

    @Test
    void testGetCategory() {
        WindowsLoginAuditGenerator generator = new WindowsLoginAuditGenerator();
        assertEquals("login.audit", generator.getCategory());
    }

    @Test
    void testLogContainsEventId() {
        WindowsLoginAuditGenerator generator = new WindowsLoginAuditGenerator();
        String log = generator.generateLog();
        
        // Should contain either 4624 (success) or 4625 (failure)
        assertTrue(log.contains("4624") || log.contains("4625"));
    }
}
