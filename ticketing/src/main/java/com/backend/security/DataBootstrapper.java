package com.backend.security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.backend.entity.Role;
import com.backend.entity.User;
import com.backend.repository.AuthRepo;

@Configuration
public class DataBootstrapper {

    @Bean
    CommandLineRunner initDatabase(AuthRepo authRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            System.out.println("====== SYSTEM BOOTSTRAP ======");

            // 1. Seed Root Admin
            if (authRepo.findByEmail("admin@system.com").isEmpty()) {
                User admin = new User();
                admin.setName("System Administrator");
                admin.setEmail("admin@system.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                authRepo.save(admin);
                System.out.println("Default Admin created -> admin@system.com : admin123");
            }

            // 2a. Seed Default Agent (Since registration only creates Employees now)
            if (authRepo.findByEmail("agent@system.com").isEmpty()) {
                User agent = new User();
                agent.setName("Support Agent Alpha");
                agent.setEmail("agent@system.com");
                agent.setPassword(passwordEncoder.encode("agent123"));
                agent.setRole(Role.AGENT);
                authRepo.save(agent);
                System.out.println("Default Agent created -> agent@system.com : agent123");
            }

            // 2b. Seed Second Agent (For load balancing auto-assign tests)
            if (authRepo.findByEmail("agent2@system.com").isEmpty()) {
                User agent2 = new User();
                agent2.setName("Support Agent Beta");
                agent2.setEmail("agent2@system.com");
                agent2.setPassword(passwordEncoder.encode("agent123"));
                agent2.setRole(Role.AGENT);
                authRepo.save(agent2);
                System.out.println("Backup Agent created -> agent2@system.com : agent123");
            }

            // 2c. Seed Third Agent
            if (authRepo.findByEmail("agent3@system.com").isEmpty()) {
                User agent3 = new User();
                agent3.setName("Support Agent Gamma");
                agent3.setEmail("agent3@system.com");
                agent3.setPassword(passwordEncoder.encode("agent123"));
                agent3.setRole(Role.AGENT);
                authRepo.save(agent3);
                System.out.println("Backup Agent created -> agent3@system.com : agent123");
            }

            // 3. Seed Default Employee (You can also just use the React UI to register these)
            if (authRepo.findByEmail("employee@system.com").isEmpty()) {
                User employee = new User();
                employee.setName("Standard Employee");
                employee.setEmail("employee@system.com");
                employee.setPassword(passwordEncoder.encode("employee123"));
                employee.setRole(Role.EMPLOYEE);
                authRepo.save(employee);
                System.out.println("Default Employee created -> employee@system.com : employee123");
            }

            System.out.println("==============================");
        };
    }
}
