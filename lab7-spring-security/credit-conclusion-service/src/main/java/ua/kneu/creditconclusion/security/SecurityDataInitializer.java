package ua.kneu.creditconclusion.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ua.kneu.creditconclusion.service.UserService;

/** Під час запуску створює ролі та адміністратора. Пароль адміністратора береться лише зі змінної середовища ADMIN_PASSWORD. */
@Slf4j
@Component
public class SecurityDataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final String adminUsername;
    private final String adminPassword;

    public SecurityDataInitializer(UserService userService,
                                   @Value("${app.security.admin-username}") String adminUsername,
                                   @Value("${app.security.admin-password:}") String adminPassword) {
        this.userService = userService;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminPassword.isBlank()) {
            log.warn("ADMIN_PASSWORD не задано: адміністратора не створено");
        }
        userService.ensureRolesAndAdmin(adminUsername, adminPassword);
        log.info("Ролі {} готові", Roles.ALL);
    }
}
