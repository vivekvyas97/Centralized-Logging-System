package com.logging.server.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogEntry {
    @JsonProperty("timestamp")
    private String timestamp;
    
    @JsonProperty("event.category")
    private String eventCategory;
    
    @JsonProperty("event.source.type")
    private String eventSourceType;
    
    @JsonProperty("username")
    private String username;
    
    @JsonProperty("hostname")
    private String hostname;
    
    @JsonProperty("severity")
    private String severity;
    
    @JsonProperty("raw.message")
    private String rawMessage;
    
    @JsonProperty("is.blacklisted")
    private boolean isBlacklisted;
    
    @JsonProperty("source.ip")
    private String sourceIp;
    
    @JsonProperty("level")
    private String level;
    
    @JsonProperty("service")
    private String service;
    
    // Derived field for service filter (e.g., "linux_login", "windows_logout")
    public String getService() {
        if (service != null) {
            return service;
        }
        if (eventSourceType == null || eventCategory == null) {
            return "unknown";
        }
        
        String category = eventCategory.replace(".", "_");
        return eventSourceType + "_" + category;
    }
    
    // Alias for severity to support "level" filter
    public String getLevel() {
        if (level != null) {
            return level;
        }
        return severity != null ? severity.toLowerCase() : "info";
    }
}
