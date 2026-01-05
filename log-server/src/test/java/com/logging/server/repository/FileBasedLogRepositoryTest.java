package com.logging.server.repository;

import com.logging.server.model.LogEntry;
import com.logging.server.model.LogQueryParams;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class FileBasedLogRepositoryTest {
    private FileBasedLogRepository repository;
    private Path testLogFile;

    @BeforeEach
    void setUp() throws IOException {
        repository = new FileBasedLogRepository();
        repository.init();
        testLogFile = Paths.get("data", "logs.json");
    }

    @AfterEach
    void tearDown() throws IOException {
        if (Files.exists(testLogFile)) {
            Files.delete(testLogFile);
        }
    }

    @Test
    void testSaveAndFindAll() {
        LogEntry log = LogEntry.builder()
            .timestamp("2025-07-29T12:35:24Z")
            .eventCategory("login.audit")
            .eventSourceType("linux")
            .username("root")
            .hostname("aiops9242")
            .severity("INFO")
            .rawMessage("<86> test")
            .isBlacklisted(false)
            .build();

        StepVerifier.create(repository.save(log))
            .verifyComplete();

        StepVerifier.create(repository.findAll())
            .expectNextMatches(entry -> 
                entry.getUsername().equals("root") &&
                entry.getEventCategory().equals("login.audit"))
            .verifyComplete();
    }

    @Test
    void testFindByQuery_FilterByService() {
        LogEntry log1 = createTestLog("linux", "login.audit", "root", "INFO");
        LogEntry log2 = createTestLog("windows", "logout.audit", "admin", "INFO");

        StepVerifier.create(repository.save(log1).then(repository.save(log2)))
            .verifyComplete();

        LogQueryParams params = LogQueryParams.builder()
            .service("linux_login_audit")
            .build();

        StepVerifier.create(repository.findByQuery(params))
            .expectNextMatches(log -> log.getUsername().equals("root"))
            .verifyComplete();
    }

    @Test
    void testFindByQuery_FilterByLevel() {
        LogEntry log1 = createTestLog("linux", "login.audit", "root", "ERROR");
        LogEntry log2 = createTestLog("linux", "login.audit", "admin", "INFO");

        StepVerifier.create(repository.save(log1).then(repository.save(log2)))
            .verifyComplete();

        LogQueryParams params = LogQueryParams.builder()
            .level("error")
            .build();

        StepVerifier.create(repository.findByQuery(params))
            .expectNextMatches(log -> log.getSeverity().equals("ERROR"))
            .verifyComplete();
    }

    @Test
    void testFindByQuery_FilterByUsername() {
        LogEntry log1 = createTestLog("linux", "login.audit", "root", "INFO");
        LogEntry log2 = createTestLog("linux", "login.audit", "admin", "INFO");

        StepVerifier.create(repository.save(log1).then(repository.save(log2)))
            .verifyComplete();

        LogQueryParams params = LogQueryParams.builder()
            .username("root")
            .build();

        StepVerifier.create(repository.findByQuery(params))
            .expectNextMatches(log -> log.getUsername().equals("root"))
            .verifyComplete();
    }

    @Test
    void testFindByQuery_FilterByBlacklisted() {
        LogEntry log1 = createTestLog("linux", "login.audit", "hacker", "INFO");
        log1.setBlacklisted(true);
        LogEntry log2 = createTestLog("linux", "login.audit", "admin", "INFO");
        log2.setBlacklisted(false);

        StepVerifier.create(repository.save(log1).then(repository.save(log2)))
            .verifyComplete();

        LogQueryParams params = LogQueryParams.builder()
            .isBlacklisted(true)
            .build();

        StepVerifier.create(repository.findByQuery(params))
            .expectNextMatches(LogEntry::isBlacklisted)
            .verifyComplete();
    }

    @Test
    void testFindByQuery_WithLimit() {
        LogEntry log1 = createTestLog("linux", "login.audit", "user1", "INFO");
        LogEntry log2 = createTestLog("linux", "login.audit", "user2", "INFO");
        LogEntry log3 = createTestLog("linux", "login.audit", "user3", "INFO");

        StepVerifier.create(
            repository.save(log1)
                .then(repository.save(log2))
                .then(repository.save(log3))
        ).verifyComplete();

        LogQueryParams params = LogQueryParams.builder()
            .limit(2)
            .build();

        StepVerifier.create(repository.findByQuery(params))
            .expectNextCount(2)
            .verifyComplete();
    }

    private LogEntry createTestLog(String sourceType, String category, String username, String severity) {
        return LogEntry.builder()
            .timestamp("2025-07-29T12:35:24Z")
            .eventCategory(category)
            .eventSourceType(sourceType)
            .username(username)
            .hostname("test-host")
            .severity(severity)
            .rawMessage("<86> test message")
            .isBlacklisted(false)
            .build();
    }
}
