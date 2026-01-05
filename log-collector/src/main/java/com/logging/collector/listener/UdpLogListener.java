package com.logging.collector.listener;

import com.logging.collector.config.CollectorConfig;
import com.logging.collector.service.LogProcessingService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.netty.Connection;
import reactor.netty.udp.UdpServer;

import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class UdpLogListener {
    private final CollectorConfig config;
    private final LogProcessingService processingService;
    private Connection connection;

    public UdpLogListener(CollectorConfig config, LogProcessingService processingService) {
        this.config = config;
        this.processingService = processingService;
    }

    @PostConstruct
    public void start() {
        log.info("Starting UDP listener on port {}", config.getUdpPort());
        
        connection = UdpServer.create()
            .host("0.0.0.0")
            .port(config.getUdpPort())
            .handle((inbound, outbound) -> {
                return inbound.receive()
                    .asString(StandardCharsets.UTF_8)
                    .doOnNext(logMessage -> {
                        log.debug("Received UDP log: {}", logMessage);
                        processingService.receiveLog(logMessage);
                    })
                    .then();
            })
            .bindNow();
        
        log.info("UDP listener started successfully on port {}", config.getUdpPort());
    }

    @PreDestroy
    public void stop() {
        if (connection != null && !connection.isDisposed()) {
            log.info("Stopping UDP listener");
            connection.disposeNow();
        }
    }
}
