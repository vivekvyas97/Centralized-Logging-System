package com.logging.client.generator;

import com.logging.client.generator.linux.LinuxLoginAuditGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LinuxLoginAuditGeneratorTest {

    @Test
    void testGenerateLog() {
        LinuxLoginAuditGenerator generator = new LinuxLoginAuditGenerator();
        String log = generator.generateLog();
        
        assertNotNull(log);
        assertFalse(log.isEmpty());
        assertTrue(log.contains("<86>") || log.contains("<38>"));
    }

    @Test
    void testGetCategory() {
        LinuxLoginAuditGenerator generator = new LinuxLoginAuditGenerator();
        assertEquals("login.audit", generator.getCategory());
    }

    @Test
    void testMultipleLogsAreUnique() {
        LinuxLoginAuditGenerator generator = new LinuxLoginAuditGenerator();
        String log1 = generator.generateLog();
        String log2 = generator.generateLog();
        
        // At least one should be different (statistically very likely)
        assertNotEquals(log1, log2);
    }
}
