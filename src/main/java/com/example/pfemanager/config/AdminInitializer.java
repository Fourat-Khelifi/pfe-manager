package com.example.pfemanager.config;

import com.example.pfemanager.dto.UserCreateDto;
import com.example.pfemanager.model.Admin;
import com.example.pfemanager.model.User;
import com.example.pfemanager.repository.UserRepository;
import com.example.pfemanager.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final UserService userService;
    private final String email;
    private final String password;

    public AdminInitializer(
            UserRepository userRepository,
            UserService userService,
            @Value("${APP_BOOTSTRAP_ADMIN_EMAIL:admin@mail.com}") String email,
            @Value("${APP_BOOTSTRAP_ADMIN_PASSWORD:11111111}") String password) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        userRepository.findByEmail(email).ifPresentOrElse(
                this::verifyExistingAdmin,
                () -> userService.createAdmin(new UserCreateDto(email, password)));
    }

    private void verifyExistingAdmin(User user) {
        if (!(user instanceof Admin)) {
            throw new IllegalStateException("L'email configuré pour l'administrateur est déjà utilisé par un autre profil.");
        }
    }
}
