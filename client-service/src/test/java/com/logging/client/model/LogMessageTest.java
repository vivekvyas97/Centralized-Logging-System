package com.logging.client.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogMessageTest {

    @Test
    void testJsonSerialization() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        LogMessage message = new LogMessage("<86> test message");
        
        String json = mapper.writeValueAsString(message);
        
        assertTrue(json.contains("\"message\""));
        assertTrue(json.contains("<86> test message"));
    }

    @Test
    void testJsonDeserialization() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String json = "{\"message\":\"<86> test log\"}";
        
        LogMessage message = mapper.readValue(json, LogMessage.class);
        
        assertNotNull(message);
        assertEquals("<86> test log", message.getMessage());
    }
}
