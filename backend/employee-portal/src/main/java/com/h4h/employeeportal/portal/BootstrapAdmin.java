package com.h4h.employeeportal.portal;

import com.h4h.employeeportal.employee.core.enumeration.*;
import com.h4h.employeeportal.employee.core.model.User;
import com.h4h.employeeportal.employee.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class BootstrapAdmin implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.findAllByStatus(UserStatusEnum.ACTIVE).stream()
                .anyMatch(u -> u.getRole() == UserRoleEnum.ADMIN
                        || u.getAdditionalRoles().contains(UserRoleEnum.ADMIN))) return;
        String username = System.getenv().getOrDefault("PORTAL_ADMIN_USERNAME", "admin");
        if (users.findByUsername(username).isPresent())
            throw new IllegalStateException(
                    "Bootstrap username already exists. Set PORTAL_ADMIN_USERNAME to an unused username.");
        String password = System.getenv("PORTAL_ADMIN_PASSWORD");
        boolean generated = password == null || password.length() < 12;
        if (generated) password = java.util.UUID.randomUUID().toString();
        var user = User.builder()
                .username(username)
                .password(encoder.encode(password))
                .role(UserRoleEnum.ADMIN)
                .status(UserStatusEnum.ACTIVE)
                .language(LanguageEnum.ENG)
                .build();
        users.save(user);
        if (generated)
            System.out.println("INITIAL PORTAL ADMIN: username=" + username + " temporary password=" + password
                    + " . Set a new password after signing in.");
    }
}
