package com.logging.client.service;

import com.logging.client.config.ClientConfig;
import com.logging.client.generator.LogGenerator;
import com.logging.client.sender.LogSender;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class LogGeneratorService {
    private final ClientConfig config;
    private final LogSender logSender;
    private final List<LogGenerator> logGenerators;
    private final Random random = new Random();
    private final AtomicLong totalLogsGenerated = new AtomicLong(0);
    private final AtomicLong totalLogsSent = new AtomicLong(0);
    private final Map<String, AtomicLong> logsByCategory = new ConcurrentHashMap<>();

    public LogGeneratorService(ClientConfig config, 
                              LogSender logSender,
                              List<LogGenerator> logGenerators) {
        this.config = config;
        this.logSender = logSender;
        this.logGenerators = filterGeneratorsByOsType(logGenerators);
    }

    private List<LogGenerator> filterGeneratorsByOsType(List<LogGenerator> generators) {
        String osType = config.getOsType().toLowerCase();
        return generators.stream()
            .filter(gen -> gen.getClass().getPackageName().contains(osType))
            .toList();
    }

    @PostConstruct
    public void startGeneratingLogs() {
        if (logGenerators.isEmpty()) {
            log.error("No log generators found for OS type: {}", config.getOsType());
            return;
        }

        log.info("Starting log generation for OS: {} with {} generators", 
            config.getOsType(), logGenerators.size());
        log.info("Sending logs to {}:{} via {}", 
            config.getLogCollector().getHost(),
            config.getLogCollector().getPort(),
            config.getLogGeneration().isUseTcp() ? "TCP" : "UDP");

        Flux.interval(Duration.ofMillis(config.getLogGeneration().getIntervalMs()))
            .flatMap(tick -> generateAndSendLog())
            .subscribeOn(Schedulers.boundedElastic())
            .subscribe(
                null,
                error -> log.error("Error in log generation: {}", error.getMessage()),
                () -> log.info("Log generation completed")
            );
    }

    private Flux<Void> generateAndSendLog() {
        // Select random generator
        LogGenerator generator = logGenerators.get(random.nextInt(logGenerators.size()));
        String logMessage = generator.generateLog();
        
        totalLogsGenerated.incrementAndGet();
        logsByCategory.computeIfAbsent(generator.getCategory(), k -> new AtomicLong(0))
            .incrementAndGet();
        
        log.info("Generated [{}]: {}", generator.getCategory(), logMessage);
        
        return logSender.sendLog(logMessage)
            .doOnSuccess(v -> totalLogsSent.incrementAndGet())
            .flux()
            .onErrorResume(e -> {
                log.error("Failed to send log: {}", e.getMessage());
                return Flux.empty();
            });
    }

    @PreDestroy
    public void cleanup() {
        log.info("Shutting down log generator service");
        logSender.close();
    }
    
    public long getTotalLogsGenerated() {
        return totalLogsGenerated.get();
    }
    
    public long getTotalLogsSent() {
        return totalLogsSent.get();
    }
    
    public Map<String, Long> getLogsByCategory() {
        Map<String, Long> result = new ConcurrentHashMap<>();
        logsByCategory.forEach((k, v) -> result.put(k, v.get()));
        return result;
    }
}
