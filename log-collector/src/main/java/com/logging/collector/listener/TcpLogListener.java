package com.logging.collector.listener;

import com.logging.collector.config.CollectorConfig;
import com.logging.collector.service.LogProcessingService;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.netty.DisposableServer;
import reactor.netty.tcp.TcpServer;

import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class TcpLogListener {
    private final CollectorConfig config;
    private final LogProcessingService processingService;
    private DisposableServer server;

    public TcpLogListener(CollectorConfig config, LogProcessingService processingService) {
        this.config = config;
        this.processingService = processingService;
    }

    @PostConstruct
    public void start() {
        log.info("Starting TCP listener on port {}", config.getTcpPort());
        
        server = TcpServer.create()
            .host("0.0.0.0")
            .port(config.getTcpPort())
            .doOnConnection(connection -> {
                log.info("TCP connection established from {}", connection.address());
                connection.addHandlerLast(new LineBasedFrameDecoder(8192));
                connection.addHandlerLast(new StringDecoder(StandardCharsets.UTF_8));
            })
            .handle((inbound, outbound) -> {
                return inbound.receive()
                    .asString(StandardCharsets.UTF_8)
                    .doOnNext(logMessage -> {
                        log.debug("Received TCP log: {}", logMessage);
                        processingService.receiveLog(logMessage);
                    })
                    .then();
            })
            .bindNow();
        
        log.info("TCP listener started successfully on port {}", config.getTcpPort());
    }

    @PreDestroy
    public void stop() {
        if (server != null && !server.isDisposed()) {
            log.info("Stopping TCP listener");
            server.disposeNow();
        }
    }
}
