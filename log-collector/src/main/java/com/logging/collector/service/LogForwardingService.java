package com.logging.collector.service;

import com.logging.collector.config.CollectorConfig;
import com.logging.collector.model.ParsedLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Service
@Slf4j
public class LogForwardingService {
    private final WebClient webClient;
    private final CollectorConfig config;

    public LogForwardingService(CollectorConfig config) {
        this.config = config;
        this.webClient = WebClient.builder()
            .baseUrl(config.getLogServerUrl())
            .build();
    }

    public Mono<Void> forwardLog(ParsedLog parsedLog) {
        return webClient.post()
            .uri("/ingest")
            .bodyValue(parsedLog)
            .retrieve()
            .bodyToMono(Void.class)
            .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                .maxBackoff(Duration.ofSeconds(5))
                .doBeforeRetry(retrySignal -> 
                    log.warn("Retrying log forwarding, attempt: {}", retrySignal.totalRetries() + 1)))
            .doOnSuccess(v -> log.debug("Log forwarded successfully"))
            .doOnError(e -> log.error("Failed to forward log after retries: {}", e.getMessage()))
            .onErrorResume(e -> Mono.empty()); // Continue processing even if forwarding fails
    }
}
