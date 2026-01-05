package com.logging.client.generator.linux;

import com.logging.client.generator.LogGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class LinuxLoginAuditGenerator implements LogGenerator {
    private final Random random = new Random();
    private final String[] usernames = {"root", "admin", "motadata", "john", "alice", "bob", "hacker"};
    private final String[] hostnames = {"aiops9242", "server-01", "web-server", "db-server"};

    @Override
    public String generateLog() {
        String username = usernames[random.nextInt(usernames.length)];
        String hostname = hostnames[random.nextInt(hostnames.length)];
        int uid = username.equals("root") ? 0 : 1000 + random.nextInt(1000);
        
        // 85% success rate
        boolean success = random.nextDouble() > 0.15;
        
        if (success) {
            int logType = random.nextInt(2);
            if (logType == 0) {
                // SSH login success
                return String.format(
                    "<86> %s sshd[%d]: Accepted publickey for %s from 192.168.1.%d port %d ssh2",
                    hostname, 10000 + random.nextInt(50000), username, 
                    random.nextInt(255), 40000 + random.nextInt(20000)
                );
            } else {
                // Sudo session opened
                return String.format(
                    "<86> %s sudo: pam_unix(sudo:session): session opened for user %s(uid=%d) by %s(uid=%d)",
                    hostname, username, uid, "motadata", 1000
                );
            }
        } else {
            // Failed login
            return String.format(
                "<38> %s sshd[%d]: Failed password for %s from 192.168.1.%d port %d ssh2",
                hostname, 10000 + random.nextInt(50000), username,
                random.nextInt(255), 40000 + random.nextInt(20000)
            );
        }
    }

    @Override
    public String getCategory() {
        return "login.audit";
    }
}
