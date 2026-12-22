package dev.vitor.stock_control.config;

import dev.vitor.stock_control.entity.Role;
import dev.vitor.stock_control.entity.User;
import dev.vitor.stock_control.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeedConfig implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminSeedRecord adminSeedRecord;

    public AdminSeedConfig(UserRepository userRepository, PasswordEncoder passwordEncoder, AdminSeedRecord adminSeedRecord) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminSeedRecord = adminSeedRecord;
    }


    @Override
    public void run(String... args) throws Exception {
        if(!userRepository.existsByEmail(adminSeedRecord.email())){
            User user = new User();
            user.setName(adminSeedRecord.name());
            user.setEmail(adminSeedRecord.email());
            user.setPassword(passwordEncoder.encode(adminSeedRecord.password()));
            user.setRole(Role.ADMIN);
            userRepository.save(user);
        }
    }
}