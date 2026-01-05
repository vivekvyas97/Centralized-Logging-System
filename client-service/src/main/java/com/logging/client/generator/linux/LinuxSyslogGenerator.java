package com.logging.client.generator.linux;

import com.logging.client.generator.LogGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class LinuxSyslogGenerator implements LogGenerator {
    private final Random random = new Random();
    private final String[] hostnames = {"aiops9242", "server-01", "web-server", "db-server"};
    private final String[] services = {"kernel", "cron", "systemd", "NetworkManager", "dhclient"};
    private final String[] users = {"root", "admin", "motadata", "john"};

    @Override
    public String generateLog() {
        String hostname = hostnames[random.nextInt(hostnames.length)];
        int logType = random.nextInt(5);
        
        return switch (logType) {
            case 0 -> // Kernel logs
                String.format("<30> %s kernel: [%d.%d] EXT4-fs (sda1): mounted filesystem with ordered data mode",
                    hostname, random.nextInt(10000), random.nextInt(1000000));
            
            case 1 -> // Cron jobs
                String.format("<86> %s CRON[%d]: (%s) CMD (/usr/local/bin/backup.sh)",
                    hostname, 1000 + random.nextInt(50000), users[random.nextInt(users.length)]);
            
            case 2 -> // Systemd
                String.format("<86> %s systemd[1]: Started %s Service.",
                    hostname, services[random.nextInt(services.length)]);
            
            case 3 -> // Network
                String.format("<86> %s NetworkManager[%d]: <info> (eth0): DHCPv4 state changed bound -> bound",
                    hostname, 500 + random.nextInt(100));
            
            default -> // Auth/sudo
                String.format("<38> %s sudo: pam_unix(sudo:auth): authentication failure; logname=%s uid=%d euid=0 tty=/dev/pts/%d",
                    hostname, users[random.nextInt(users.length)], 1000 + random.nextInt(1000), random.nextInt(10));
        };
    }

    @Override
    public String getCategory() {
        return "syslog";
    }
}
