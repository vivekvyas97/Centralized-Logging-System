package com.logging.server.service;

import com.logging.server.model.LogEntry;
import com.logging.server.model.LogQueryParams;
import com.logging.server.repository.LogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
@Slf4j
public class LogService {
    private final LogRepository logRepository;
    private final AtomicLong totalLogsIngested = new AtomicLong(0);
    private final Map<String, AtomicLong> logsByCategory = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> logsBySeverity = new ConcurrentHashMap<>();

    public LogService(LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public Mono<Void> ingestLog(LogEntry logEntry) {
        return logRepository.save(logEntry)
            .doOnSuccess(v -> {
                totalLogsIngested.incrementAndGet();
                
                // Update category metrics
                String category = logEntry.getEventCategory();
                if (category != null) {
                    logsByCategory.computeIfAbsent(category, k -> new AtomicLong(0))
                        .incrementAndGet();
                }
                
                // Update severity metrics
                String severity = logEntry.getSeverity();
                if (severity != null) {
                    logsBySeverity.computeIfAbsent(severity, k -> new AtomicLong(0))
                        .incrementAndGet();
                }
                
                log.debug("Ingested log: {} - {}", logEntry.getEventCategory(), logEntry.getUsername());
            })
            .doOnError(e -> log.error("Failed to ingest log: {}", e.getMessage()));
    }

    public Flux<LogEntry> queryLogs(LogQueryParams params) {
        return logRepository.findByQuery(params)
            .doOnSubscribe(s -> log.debug("Querying logs with params: {}", params));
    }

    public Mono<Map<String, Object>> getMetrics() {
        return Mono.fromCallable(() -> {
            Map<String, Object> metrics = new ConcurrentHashMap<>();
            metrics.put("totalLogsReceived", totalLogsIngested.get());
            
            Map<String, Long> categoryMap = new ConcurrentHashMap<>();
            logsByCategory.forEach((k, v) -> categoryMap.put(k, v.get()));
            metrics.put("logsByCategory", categoryMap);
            
            Map<String, Long> severityMap = new ConcurrentHashMap<>();
            logsBySeverity.forEach((k, v) -> severityMap.put(k, v.get()));
            metrics.put("logsBySeverity", severityMap);
            
            return metrics;
        });
    }
}
