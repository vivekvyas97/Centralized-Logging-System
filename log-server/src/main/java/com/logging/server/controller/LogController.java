package com.logging.server.controller;

import com.logging.server.model.LogEntry;
import com.logging.server.model.LogQueryParams;
import com.logging.server.service.LogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
public class LogController {
    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @PostMapping("/ingest")
    public Mono<ResponseEntity<Void>> ingestLog(@RequestBody LogEntry logEntry) {
        log.info("Received log for ingestion: {} - {}", 
            logEntry.getEventCategory(), logEntry.getUsername());
        
        return logService.ingestLog(logEntry)
            .then(Mono.just(ResponseEntity.status(HttpStatus.CREATED).<Void>build()))
            .onErrorResume(e -> {
                log.error("Error ingesting log: {}", e.getMessage());
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).<Void>build());
            });
    }

    @GetMapping("/logs")
    public Flux<LogEntry> queryLogs(
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String username,
            @RequestParam(name = "is.blacklisted", required = false) Boolean isBlacklisted,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String sort) {
        
        LogQueryParams params = LogQueryParams.builder()
            .service(service)
            .level(level)
            .username(username)
            .isBlacklisted(isBlacklisted)
            .limit(limit != null ? limit : 100) // Default limit
            .sort(sort)
            .build();
        
        log.info("Query logs with params: service={}, level={}, username={}, isBlacklisted={}, limit={}, sort={}",
            service, level, username, isBlacklisted, limit, sort);
        
        return logService.queryLogs(params);
    }

    @GetMapping("/metrics")
    public Mono<Object> getMetrics() {
        return logService.getMetrics()
            .map(metrics -> (Object) metrics);
    }
}
