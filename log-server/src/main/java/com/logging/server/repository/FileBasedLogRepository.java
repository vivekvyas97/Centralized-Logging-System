package com.logging.server.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.logging.server.model.LogEntry;
import com.logging.server.model.LogQueryParams;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Stream;

@Repository
@Slf4j
public class FileBasedLogRepository implements LogRepository {
    private static final String DATA_DIR = "data";
    private static final String LOG_FILE = "logs.json";
    private final Path logFilePath;
    private final ObjectMapper objectMapper;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public FileBasedLogRepository() {
        this.logFilePath = Paths.get(DATA_DIR, LOG_FILE);
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(logFilePath.getParent());
            if (!Files.exists(logFilePath)) {
                Files.createFile(logFilePath);
                log.info("Created log file at: {}", logFilePath.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("Failed to initialize log file: {}", e.getMessage());
        }
    }

    @Override
    public Mono<Void> save(LogEntry logEntry) {
        return Mono.fromRunnable(() -> {
            lock.writeLock().lock();
            try {
                String json = objectMapper.writeValueAsString(logEntry);
                Files.writeString(logFilePath, json + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                log.debug("Saved log entry: {}", logEntry.getTimestamp());
            } catch (IOException e) {
                log.error("Failed to save log entry: {}", e.getMessage());
                throw new RuntimeException("Failed to save log entry", e);
            } finally {
                lock.writeLock().unlock();
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Override
    public Flux<LogEntry> findAll() {
        return Flux.defer(() -> {
            lock.readLock().lock();
            try {
                if (!Files.exists(logFilePath) || Files.size(logFilePath) == 0) {
                    return Flux.empty();
                }
                
                List<LogEntry> logs = Files.lines(logFilePath)
                    .filter(line -> !line.trim().isEmpty())
                    .map(this::parseLogEntry)
                    .filter(log -> log != null)
                    .toList();
                
                return Flux.fromIterable(logs);
            } catch (IOException e) {
                log.error("Failed to read logs: {}", e.getMessage());
                return Flux.error(new RuntimeException("Failed to read logs", e));
            } finally {
                lock.readLock().unlock();
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<LogEntry> findByQuery(LogQueryParams params) {
        return findAll()
            .filter(log -> matchesFilters(log, params))
            .sort(getComparator(params.getSort()))
            .take(params.getLimit() != null ? params.getLimit() : Long.MAX_VALUE);
    }

    @Override
    public Mono<Long> count() {
        return findAll().count();
    }

    private boolean matchesFilters(LogEntry log, LogQueryParams params) {
        // Filter by service (e.g., "linux_login", "windows_logout")
        if (params.getService() != null && !params.getService().isEmpty()) {
            if (!log.getService().equalsIgnoreCase(params.getService())) {
                return false;
            }
        }

        // Filter by level (severity)
        if (params.getLevel() != null && !params.getLevel().isEmpty()) {
            if (!log.getLevel().equalsIgnoreCase(params.getLevel())) {
                return false;
            }
        }

        // Filter by username
        if (params.getUsername() != null && !params.getUsername().isEmpty()) {
            if (log.getUsername() == null || 
                !log.getUsername().equalsIgnoreCase(params.getUsername())) {
                return false;
            }
        }

        // Filter by blacklist status
        if (params.getIsBlacklisted() != null) {
            if (log.isBlacklisted() != params.getIsBlacklisted()) {
                return false;
            }
        }

        return true;
    }

    private Comparator<LogEntry> getComparator(String sortField) {
        if (sortField == null || sortField.isEmpty() || sortField.equalsIgnoreCase("timestamp")) {
            return Comparator.comparing(LogEntry::getTimestamp).reversed();
        }
        
        return switch (sortField.toLowerCase()) {
            case "severity", "level" -> Comparator.comparing(LogEntry::getSeverity);
            case "username" -> Comparator.comparing(LogEntry::getUsername, 
                Comparator.nullsLast(String::compareTo));
            case "hostname" -> Comparator.comparing(LogEntry::getHostname,
                Comparator.nullsLast(String::compareTo));
            default -> Comparator.comparing(LogEntry::getTimestamp).reversed();
        };
    }

    private LogEntry parseLogEntry(String json) {
        try {
            return objectMapper.readValue(json, LogEntry.class);
        } catch (IOException e) {
            log.error("Failed to parse log entry: {}", e.getMessage());
            return null;
        }
    }
}
