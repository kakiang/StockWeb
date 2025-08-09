package com.kakiang.StockWeb;

import com.kakiang.StockWeb.security.domain.Role;
import com.kakiang.StockWeb.security.domain.RoleRepository;
import com.kakiang.StockWeb.security.domain.User;
import com.kakiang.StockWeb.security.domain.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository userRepo, RoleRepository roleRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        Role adminRole = roleRepo.findByName("ROLE_ADMIN").orElseGet(() ->
                roleRepo.save(new Role("ROLE_ADMIN")));

        Role userRole = roleRepo.findByName("ROLE_USER").orElseGet(() ->
                roleRepo.save(new Role("ROLE_USER")));

        if (userRepo.findByUsername("admin").isEmpty()) {
            User admin = new User("admin", encoder.encode("admin123"));
            admin.getRoles().add(adminRole);
            userRepo.save(admin);
        }

        if (userRepo.findByUsername("user").isEmpty()) {
            User user = new User("user", encoder.encode("user123"));
            user.getRoles().add(userRole);
            userRepo.save(user);
        }

        if (userRepo.findByUsername("john").isEmpty()) {
            User user = new User("john", encoder.encode("john123"));
            user.getRoles().add(userRole);
            userRepo.save(user);
        }
    }
}
