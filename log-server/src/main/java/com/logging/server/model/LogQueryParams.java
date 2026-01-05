package com.logging.server.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LogQueryParams {
    private String service;        // e.g., "linux_login", "windows_logout"
    private String level;          // e.g., "error", "warn", "info"
    private String username;
    private Boolean isBlacklisted;
    private Integer limit;
    private String sort;           // e.g., "timestamp"
}
