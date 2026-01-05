package com.logging.client.generator.windows;

import com.logging.client.generator.LogGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class WindowsLogoutAuditGenerator implements LogGenerator {
    private final Random random = new Random();
    private final String[] usernames = {"Administrator", "Motadata", "John", "Alice", "Bob"};
    private final String[] hostnames = {"WIN-EQ5V3RA5F7H", "WIN-SERVER01", "WIN-DESKTOP", "WIN-WEB01"};
    private final String[] domains = {"WORKGROUP", "CORP", "LOCAL"};

    @Override
    public String generateLog() {
        String username = usernames[random.nextInt(usernames.length)];
        String hostname = hostnames[random.nextInt(hostnames.length)];
        String domain = domains[random.nextInt(domains.length)];
        
        int logType = random.nextInt(2);
        
        if (logType == 0) {
            // User logoff - Event ID 4634
            return String.format(
                "<134> %s Microsoft-Windows-Security-Auditing: 4634: An account was logged off. Account Name: %s, Account Domain: %s, Logon ID: 0x%X",
                hostname, username, domain, random.nextInt(0xFFFFFF)
            );
        } else {
            // Session disconnected - Event ID 4647
            return String.format(
                "<134> %s Microsoft-Windows-Security-Auditing: 4647: User initiated logoff. Account Name: %s, Account Domain: %s, Logon ID: 0x%X",
                hostname, username, domain, random.nextInt(0xFFFFFF)
            );
        }
    }

    @Override
    public String getCategory() {
        return "logout.audit";
    }
}
