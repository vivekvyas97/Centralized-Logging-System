package com.logging.collector.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedLog {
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
}
