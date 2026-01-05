package com.logging.client.generator.windows;

import com.logging.client.generator.LogGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class WindowsLoginAuditGenerator implements LogGenerator {
    private final Random random = new Random();
    private final String[] usernames = {"Administrator", "Motadata", "John", "Alice", "Bob", "Guest", "Hacker"};
    private final String[] hostnames = {"WIN-EQ5V3RA5F7H", "WIN-SERVER01", "WIN-DESKTOP", "WIN-WEB01"};
    private final String[] domains = {"WORKGROUP", "CORP", "LOCAL"};

    @Override
    public String generateLog() {
        String username = usernames[random.nextInt(usernames.length)];
        String hostname = hostnames[random.nextInt(hostnames.length)];
        String domain = domains[random.nextInt(domains.length)];
        
        // 80% success rate
        boolean success = random.nextDouble() > 0.20;
        
        if (success) {
            // Successful login - Event ID 4624
            return String.format(
                "<134> %s Microsoft-Windows-Security-Auditing: 4624: An account was successfully logged on. Account Name: %s, Account Domain: %s, Logon Type: %d, Logon ID: 0x%X",
                hostname, username, domain, random.nextInt(3) + 2, random.nextInt(0xFFFFFF)
            );
        } else {
            // Failed login - Event ID 4625
            return String.format(
                "<134> %s Microsoft-Windows-Security-Auditing: 4625: An account failed to log on. Account Name: %s, Account Domain: %s, Failure Reason: Bad password, Source Network Address: 192.168.1.%d",
                hostname, username, domain, random.nextInt(255)
            );
        }
    }

    @Override
    public String getCategory() {
        return "login.audit";
    }
}
