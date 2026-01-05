package com.logging.collector.parser;

import com.logging.collector.model.ParsedLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Slf4j
public class LogParser {
    
    // Syslog priority pattern: <priority>
    private static final Pattern PRIORITY_PATTERN = Pattern.compile("^<(\\d+)>\\s*(.*)");
    
    // Linux patterns
    private static final Pattern LINUX_SSH_SUCCESS = Pattern.compile("(\\S+)\\s+sshd\\[\\d+\\]:\\s+Accepted\\s+\\w+\\s+for\\s+(\\w+)\\s+from\\s+([\\d.]+)");
    private static final Pattern LINUX_SSH_FAILED = Pattern.compile("(\\S+)\\s+sshd\\[\\d+\\]:\\s+Failed\\s+password\\s+for\\s+(\\w+)\\s+from\\s+([\\d.]+)");
    private static final Pattern LINUX_SUDO = Pattern.compile("(\\S+)\\s+sudo:.*session\\s+(opened|closed)\\s+for\\s+user\\s+(\\w+)");
    private static final Pattern LINUX_SYSLOG = Pattern.compile("(\\S+)\\s+(kernel|CRON|systemd|NetworkManager)");
    
    // Windows patterns
    private static final Pattern WINDOWS_LOGIN = Pattern.compile("(WIN-\\S+)\\s+Microsoft-Windows-Security-Auditing:\\s+(\\d+):.*Account Name:\\s+(\\w+)");
    private static final Pattern WINDOWS_IP = Pattern.compile("Source Network Address:\\s+([\\d.]+)");
    
    public ParsedLog parse(String rawMessage) {
        try {
            ParsedLog.ParsedLogBuilder builder = ParsedLog.builder()
                .timestamp(Instant.now().toString())
                .rawMessage(rawMessage)
                .isBlacklisted(false);
            
            // Extract priority and determine severity
            Matcher priorityMatcher = PRIORITY_PATTERN.matcher(rawMessage);
            String messageWithoutPriority = rawMessage;
            
            if (priorityMatcher.find()) {
                int priority = Integer.parseInt(priorityMatcher.group(1));
                builder.severity(getSeverityFromPriority(priority));
                messageWithoutPriority = priorityMatcher.group(2);
            } else {
                builder.severity("INFO");
            }
            
            // Determine OS type and parse accordingly
            if (messageWithoutPriority.contains("Microsoft-Windows-Security-Auditing")) {
                parseWindowsLog(builder, messageWithoutPriority);
            } else {
                parseLinuxLog(builder, messageWithoutPriority);
            }
            
            return builder.build();
            
        } catch (Exception e) {
            log.error("Error parsing log: {}", e.getMessage());
            return createDefaultParsedLog(rawMessage);
        }
    }
    
    private void parseLinuxLog(ParsedLog.ParsedLogBuilder builder, String message) {
        builder.eventSourceType("linux");
        
        // Try SSH success
        Matcher sshSuccessMatcher = LINUX_SSH_SUCCESS.matcher(message);
        if (sshSuccessMatcher.find()) {
            builder.hostname(sshSuccessMatcher.group(1))
                   .username(sshSuccessMatcher.group(2))
                   .sourceIp(sshSuccessMatcher.group(3))
                   .eventCategory("login.audit");
            return;
        }
        
        // Try SSH failed
        Matcher sshFailedMatcher = LINUX_SSH_FAILED.matcher(message);
        if (sshFailedMatcher.find()) {
            builder.hostname(sshFailedMatcher.group(1))
                   .username(sshFailedMatcher.group(2))
                   .sourceIp(sshFailedMatcher.group(3))
                   .eventCategory("login.audit")
                   .severity("WARN");
            return;
        }
        
        // Try sudo
        Matcher sudoMatcher = LINUX_SUDO.matcher(message);
        if (sudoMatcher.find()) {
            String action = sudoMatcher.group(2);
            builder.hostname(sudoMatcher.group(1))
                   .username(sudoMatcher.group(3))
                   .eventCategory(action.equals("opened") ? "login.audit" : "logout.audit");
            return;
        }
        
        // Try syslog
        Matcher syslogMatcher = LINUX_SYSLOG.matcher(message);
        if (syslogMatcher.find()) {
            builder.hostname(syslogMatcher.group(1))
                   .eventCategory("syslog")
                   .username("system");
            return;
        }
        
        // Default for unparsed Linux logs
        extractHostnameFromMessage(builder, message);
        builder.eventCategory("syslog")
               .username("unknown");
    }
    
    private void parseWindowsLog(ParsedLog.ParsedLogBuilder builder, String message) {
        builder.eventSourceType("windows");
        
        Matcher loginMatcher = WINDOWS_LOGIN.matcher(message);
        if (loginMatcher.find()) {
            String hostname = loginMatcher.group(1);
            String eventId = loginMatcher.group(2);
            String username = loginMatcher.group(3);
            
            builder.hostname(hostname)
                   .username(username);
            
            // Determine category based on Event ID
            switch (eventId) {
                case "4624" -> builder.eventCategory("login.audit");
                case "4625" -> {
                    builder.eventCategory("login.audit").severity("WARN");
                }
                case "4634", "4647" -> builder.eventCategory("logout.audit");
                default -> builder.eventCategory("event.log");
            }
            
            // Extract IP if present
            Matcher ipMatcher = WINDOWS_IP.matcher(message);
            if (ipMatcher.find()) {
                builder.sourceIp(ipMatcher.group(1));
            }
        } else {
            // Default for unparsed Windows logs
            extractHostnameFromMessage(builder, message);
            builder.eventCategory("event.log")
                   .username("unknown");
        }
    }
    
    private void extractHostnameFromMessage(ParsedLog.ParsedLogBuilder builder, String message) {
        String[] parts = message.split("\\s+");
        if (parts.length > 0) {
            builder.hostname(parts[0]);
        } else {
            builder.hostname("unknown");
        }
    }
    
    private String getSeverityFromPriority(int priority) {
        int severity = priority & 0x07; // Last 3 bits
        
        return switch (severity) {
            case 0, 1, 2, 3 -> "ERROR";  // Emergency, Alert, Critical, Error
            case 4 -> "WARN";             // Warning
            case 5, 6 -> "INFO";          // Notice, Informational
            case 7 -> "DEBUG";            // Debug
            default -> "INFO";
        };
    }
    
    private ParsedLog createDefaultParsedLog(String rawMessage) {
        return ParsedLog.builder()
            .timestamp(Instant.now().toString())
            .eventCategory("unknown")
            .eventSourceType("unknown")
            .username("unknown")
            .hostname("unknown")
            .severity("INFO")
            .rawMessage(rawMessage)
            .isBlacklisted(false)
            .build();
    }
}
