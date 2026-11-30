package com.goldenlife.backend.config;

import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Controlled, idempotent Super Admin bootstrapper for all environments.
 * Reads SUPER_ADMIN_EMAIL and SUPER_ADMIN_INITIAL_PASSWORD from environment variables.
 * Never logs credentials and never overwrites an existing active SUPER_ADMIN.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class SuperAdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SuperAdminBootstrapRunner.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserAuditService auditService;
    private final Environment environment;

    public SuperAdminBootstrapRunner(
            RoleRepository roleRepository,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder,
            UserAuditService auditService,
            Environment environment
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(String... args) {
        String email = environment.getProperty("SUPER_ADMIN_EMAIL");
        String initialPassword = environment.getProperty("SUPER_ADMIN_INITIAL_PASSWORD");
        if (email == null || email.isBlank() || initialPassword == null || initialPassword.isBlank()) {
            return;
        }

        String normalizedEmail = email.trim().toLowerCase();
        Role superAdminRole = roleRepository.findByRoleName("SUPER_ADMIN").orElseGet(() -> {
            Role r = new Role();
            r.setRoleName("SUPER_ADMIN");
            r.setRoleDescription("Full platform administrator");
            r.setActive(true);
            return roleRepository.save(r);
        });

        long activeSuperAdmins = userRoleRepository.countActiveUsersWithRole("SUPER_ADMIN");
        if (activeSuperAdmins > 0) {
            log.info("Active SUPER_ADMIN already exists (count={}); skipping bootstrap.", activeSuperAdmins);
            return;
        }

        String mobile = environment.getProperty("SUPER_ADMIN_MOBILE", "9999999998").trim();
        String fullName = environment.getProperty("SUPER_ADMIN_NAME", "Golden Life Super Admin").trim();

        User admin = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseGet(() -> {
                    User u = new User();
                    u.setFullName(fullName);
                    u.setEmail(normalizedEmail);
                    u.setMobileNumber(mobile);
                    u.setPasswordHash(passwordEncoder.encode(initialPassword));
                    u.setAccountStatus(UserStatus.ACTIVE);
                    u.setEmailVerified(true);
                    u.setMobileVerified(true);
                    return userRepository.save(u);
                });

        if (!userRoleRepository.existsByUser_UserIdAndRole_RoleId(admin.getUserId(), superAdminRole.getRoleId())) {
            userRoleRepository.save(new UserRole(admin, superAdminRole));
        }

        auditService.recordEvent(
                admin,
                "SUPER_ADMIN_BOOTSTRAPPED",
                "Initial SUPER_ADMIN verified/bootstrapped via controlled environment configuration",
                "USER",
                admin.getUserId().toString()
        );
        log.info("Super Admin bootstrap completed (userId={}).", admin.getUserId());
    }
}
