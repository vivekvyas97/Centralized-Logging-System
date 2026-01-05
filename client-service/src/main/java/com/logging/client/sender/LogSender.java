package com.logging.client.sender;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.logging.client.config.ClientConfig;
import com.logging.client.model.LogMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.netty.tcp.TcpClient;
import reactor.netty.udp.UdpClient;

import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class LogSender {
    private final ClientConfig config;
    private final ObjectMapper objectMapper;
    private final TcpClient tcpClient;

    public LogSender(ClientConfig config, ObjectMapper objectMapper) {
        this.config = config;
        this.objectMapper = new ObjectMapper();
        
        // Create TCP client (not connected yet)
        this.tcpClient = TcpClient.create()
            .host(config.getLogCollector().getHost())
            .port(config.getLogCollector().getPort());
        
        log.info("LogSender initialized for {}:{}", 
            config.getLogCollector().getHost(), 
            config.getLogCollector().getPort());
    }

    public Mono<Void> sendLog(String logMessage) {
        try {
            LogMessage message = new LogMessage(logMessage);
            String jsonMessage = objectMapper.writeValueAsString(message) + "\n";
            
            if (config.getLogGeneration().isUseTcp()) {
                return sendViaTcp(jsonMessage);
            } else {
                return sendViaUdp(jsonMessage);
            }
        } catch (Exception e) {
            log.error("Error sending log: {}", e.getMessage());
            return Mono.empty();
        }
    }

    private Mono<Void> sendViaTcp(String jsonMessage) {
        return tcpClient.connect()
            .flatMap(connection -> 
                connection.outbound()
                    .sendString(Mono.just(jsonMessage), StandardCharsets.UTF_8)
                    .then()
                    .then(Mono.delay(java.time.Duration.ofMillis(50))) // Small delay to ensure transmission
                    .doFinally(signalType -> connection.dispose())
            )
            .doOnSuccess(v -> log.debug("Log sent via TCP"))
            .doOnError(e -> log.error("Error sending via TCP: {}", e.getMessage()))
            .onErrorResume(e -> Mono.empty())
            .then();
    }

    private Mono<Void> sendViaUdp(String jsonMessage) {
        return UdpClient.create()
            .host(config.getLogCollector().getHost())
            .port(config.getLogCollector().getPort())
            .connect()
            .flatMap(connection -> 
                connection.outbound()
                    .sendString(Mono.just(jsonMessage), StandardCharsets.UTF_8)
                    .then()
                    .doFinally(signalType -> connection.dispose())
            )
            .doOnSuccess(v -> log.debug("Log sent via UDP"))
            .doOnError(e -> log.error("Error sending via UDP: {}", e.getMessage()))
            .then();
    }

    public void close() {
        log.info("LogSender shutdown");
    }
}
