package com.logging.collector.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.logging.collector.config.CollectorConfig;
import com.logging.collector.model.ParsedLog;
import com.logging.collector.model.RawLogMessage;
import com.logging.collector.parser.LogParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
@Slf4j
public class LogProcessingService {
    private final LogParser logParser;
    private final BlacklistService blacklistService;
    private final LogForwardingService forwardingService;
    private final CollectorConfig config;
    private final ObjectMapper objectMapper;
    
    private final Sinks.Many<String> logSink;
    private final AtomicLong totalLogsReceived = new AtomicLong(0);
    private final AtomicLong totalLogsProcessed = new AtomicLong(0);
    private final AtomicLong totalLogsForwarded = new AtomicLong(0);
    private final Map<String, AtomicLong> logsByCategory = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> logsBySeverity = new ConcurrentHashMap<>();

    public LogProcessingService(LogParser logParser,
                               BlacklistService blacklistService,
                               LogForwardingService forwardingService,
                               CollectorConfig config) {
        this.logParser = logParser;
        this.blacklistService = blacklistService;
        this.forwardingService = forwardingService;
        this.config = config;
        this.objectMapper = new ObjectMapper();
        
        // Create a bounded sink with backpressure
        this.logSink = Sinks.many().multicast()
            .onBackpressureBuffer(config.getQueueCapacity());
    }

    @PostConstruct
    public void startProcessing() {
        log.info("Starting log processing pipeline with {} workers and queue capacity {}",
            config.getWorkerPoolSize(), config.getQueueCapacity());
        
        logSink.asFlux()
            .parallel(config.getWorkerPoolSize())
            .runOn(Schedulers.boundedElastic())
            .flatMap(this::processLog)
            .sequential()
            .subscribe(
                result -> log.debug("Log processing completed"),
                error -> log.error("Error in processing pipeline: {}", error.getMessage()),
                () -> log.info("Processing pipeline completed")
            );
    }

    public void receiveLog(String rawLog) {
        totalLogsReceived.incrementAndGet();
        
        Sinks.EmitResult result = logSink.tryEmitNext(rawLog);
        
        if (result.isFailure()) {
            log.warn("Failed to emit log to processing queue: {}. Queue might be full.", result);
        }
    }

    private Flux<Void> processLog(String rawLog) {
        return Flux.defer(() -> {
            try {
                // Parse JSON to extract message
                RawLogMessage rawMessage = objectMapper.readValue(rawLog, RawLogMessage.class);
                String message = rawMessage.getMessage();
                
                log.debug("Processing log: {}", message);
                
                // Parse the log
                ParsedLog parsedLog = logParser.parse(message);
                
                // Enrich with blacklist
                blacklistService.enrichWithBlacklist(parsedLog);
                
                totalLogsProcessed.incrementAndGet();
                
                // Update metrics
                if (parsedLog.getEventCategory() != null) {
                    logsByCategory.computeIfAbsent(parsedLog.getEventCategory(), k -> new AtomicLong(0))
                        .incrementAndGet();
                }
                if (parsedLog.getSeverity() != null) {
                    logsBySeverity.computeIfAbsent(parsedLog.getSeverity(), k -> new AtomicLong(0))
                        .incrementAndGet();
                }
                
                // Forward to log-server
                return forwardingService.forwardLog(parsedLog)
                    .doOnSuccess(v -> totalLogsForwarded.incrementAndGet())
                    .flux();
                    
            } catch (Exception e) {
                log.error("Error processing log: {}", e.getMessage());
                return Flux.empty();
            }
        });
    }

    public long getTotalLogsReceived() {
        return totalLogsReceived.get();
    }

    public long getTotalLogsProcessed() {
        return totalLogsProcessed.get();
    }

    public long getTotalLogsForwarded() {
        return totalLogsForwarded.get();
    }
    
    public Map<String, Long> getLogsByCategory() {
        Map<String, Long> result = new ConcurrentHashMap<>();
        logsByCategory.forEach((k, v) -> result.put(k, v.get()));
        return result;
    }
    
    public Map<String, Long> getLogsBySeverity() {
        Map<String, Long> result = new ConcurrentHashMap<>();
        logsBySeverity.forEach((k, v) -> result.put(k, v.get()));
        return result;
    }
}
