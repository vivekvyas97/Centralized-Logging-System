package com.logging.server.repository;

import com.logging.server.model.LogEntry;
import com.logging.server.model.LogQueryParams;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LogRepository {
    Mono<Void> save(LogEntry logEntry);
    Flux<LogEntry> findAll();
    Flux<LogEntry> findByQuery(LogQueryParams params);
    Mono<Long> count();
}
