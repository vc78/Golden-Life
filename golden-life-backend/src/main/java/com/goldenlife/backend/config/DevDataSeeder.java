package com.goldenlife.backend.config;

import com.goldenlife.backend.modules.payment.entity.PaymentMethod;
import com.goldenlife.backend.modules.payment.enums.PaymentMethodType;
import com.goldenlife.backend.modules.payment.repository.PaymentMethodRepository;
import com.goldenlife.backend.modules.user.entity.*;
import com.goldenlife.backend.modules.user.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Idempotent development-only reference data seeder for roles, permissions,
 * payment methods, and an optional initial admin user from DEV_ADMIN_PASSWORD.
 */
@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private static final Map<String, String> CORE_ROLES = Map.of(
            "SUPER_ADMIN", "Full platform administrator",
            "CUSTOMER", "Standard Golden Life customer",
            "CUSTOMER_SUPPORT", "Customer support agent",
            "ORDER_MANAGER", "Order operations manager",
            "FINANCE_ADMIN", "Finance and payment administrator",
            "INVENTORY_MANAGER", "Warehouse and inventory manager",
            "AUDITOR", "Read-only compliance and analytics auditor",
            "SERVICE_COORDINATOR", "Membership and service coordinator"
    );

    private static final List<String[]> CORE_PERMISSIONS = List.of(
            new String[]{"PRODUCT_VIEW", "CATALOG", "View catalog products"},
            new String[]{"PRODUCT_CREATE", "CATALOG", "Create catalog products"},
            new String[]{"PRODUCT_UPDATE", "CATALOG", "Update catalog products"},
            new String[]{"PRODUCT_DELETE", "CATALOG", "Delete catalog products"},
            new String[]{"ORDER_VIEW", "ORDER", "View all orders"},
            new String[]{"ORDER_UPDATE", "ORDER", "Update order status"},
            new String[]{"ORDER_CANCEL", "ORDER", "Cancel orders"},
            new String[]{"ORDER_REFUND", "ORDER", "Process order refunds"},
            new String[]{"FINANCE_VIEW", "PAYMENT", "View payments and reconciliation"},
            new String[]{"FINANCE_MANAGE", "PAYMENT", "Manage payment methods and reconciliation"},
            new String[]{"REFUND_PROCESS", "PAYMENT", "Process payment refunds"},
            new String[]{"SERVICE_MANAGE", "MEMBERSHIP", "Manage memberships and plans"},
            new String[]{"SUPPORT_VIEW", "SUPPORT", "View support tickets"},
            new String[]{"SUPPORT_MANAGE", "SUPPORT", "Manage support tickets"},
            new String[]{"INVENTORY_VIEW", "INVENTORY", "View inventory and warehouses"},
            new String[]{"INVENTORY_UPDATE", "INVENTORY", "Update inventory and transfers"},
            new String[]{"INVENTORY_ADJUST", "INVENTORY", "Approve inventory adjustments"},
            new String[]{"REPORT_VIEW", "ANALYTICS", "View analytics and reports"},
            new String[]{"REPORT_EXPORT", "ANALYTICS", "Execute and export reports"},
            new String[]{"USER_VIEW", "USER", "View users and security audit logs"},
            new String[]{"USER_UPDATE", "USER", "Update user status and roles"},
            new String[]{"USER_BLOCK", "USER", "Block or unblock users"}
    );

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public DevDataSeeder(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            RolePermissionRepository rolePermissionRepository,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            PaymentMethodRepository paymentMethodRepository,
            PasswordEncoder passwordEncoder,
            Environment environment
    ) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role superAdmin = seedRoles();
        seedPermissions(superAdmin);
        seedPaymentMethods();
        seedDevAdmin(superAdmin);
    }

    private Role seedRoles() {
        Role superAdmin = null;
        for (Map.Entry<String, String> entry : CORE_ROLES.entrySet()) {
            Role role = roleRepository.findByRoleName(entry.getKey()).orElseGet(() -> {
                Role r = new Role();
                r.setRoleName(entry.getKey());
                r.setRoleDescription(entry.getValue());
                r.setActive(true);
                return roleRepository.save(r);
            });
            if ("SUPER_ADMIN".equals(entry.getKey())) {
                superAdmin = role;
            }
        }
        return superAdmin;
    }

    private void seedPermissions(Role superAdmin) {
        List<Long> existingIds = rolePermissionRepository.findAllByRoleIdsWithPermission(List.of(superAdmin.getRoleId()))
                .stream()
                .map(rp -> rp.getPermission().getPermissionId())
                .toList();

        for (String[] def : CORE_PERMISSIONS) {
            Permission perm = permissionRepository.findByPermissionName(def[0]).orElseGet(() -> {
                Permission p = new Permission();
                p.setPermissionName(def[0]);
                p.setModuleName(def[1]);
                p.setPermissionDescription(def[2]);
                return permissionRepository.save(p);
            });
            if (!existingIds.contains(perm.getPermissionId())) {
                RolePermission rp = new RolePermission();
                rp.setRole(superAdmin);
                rp.setPermission(perm);
                rolePermissionRepository.save(rp);
            }
        }

        roleRepository.findByRoleName("INVENTORY_MANAGER").ifPresent(invRole -> {
            List<Long> invExisting = rolePermissionRepository.findAllByRoleIdsWithPermission(List.of(invRole.getRoleId()))
                    .stream()
                    .map(rp -> rp.getPermission().getPermissionId())
                    .toList();
            for (String pName : List.of("INVENTORY_VIEW", "INVENTORY_UPDATE", "INVENTORY_ADJUST")) {
                permissionRepository.findByPermissionName(pName).ifPresent(perm -> {
                    if (!invExisting.contains(perm.getPermissionId())) {
                        RolePermission rp = new RolePermission();
                        rp.setRole(invRole);
                        rp.setPermission(perm);
                        rolePermissionRepository.save(rp);
                    }
                });
            }
        });
    }

    private void seedPaymentMethods() {
        seedMethod("RAZORPAY_UPI", "UPI (Razorpay)", PaymentMethodType.UPI, "RAZORPAY", true, true, (short) 1);
        seedMethod("RAZORPAY_CARD", "Credit / Debit Card", PaymentMethodType.CARD, "RAZORPAY", true, true, (short) 2);
        seedMethod("RAZORPAY_NETBANKING", "Net Banking", PaymentMethodType.NET_BANKING, "RAZORPAY", true, true, (short) 3);
        seedMethod("COD", "Cash on Delivery", PaymentMethodType.CASH_ON_DELIVERY, "INTERNAL", false, false, (short) 4);
    }

    private void seedMethod(
            String code,
            String name,
            PaymentMethodType type,
            String provider,
            boolean online,
            boolean supportsRefunds,
            short order
    ) {
        if (paymentMethodRepository.findByMethodCodeIgnoreCase(code).isEmpty()) {
            PaymentMethod method = new PaymentMethod();
            method.setMethodCode(code);
            method.setMethodName(name);
            method.setMethodType(type);
            method.setPaymentProvider(provider);
            method.setOnline(online);
            method.setSupportsRefunds(supportsRefunds);
            method.setActive(true);
            method.setDisplayOrder(order);
            paymentMethodRepository.save(method);
        }
    }

    private void seedDevAdmin(Role superAdmin) {
        String adminPassword = environment.getProperty("DEV_ADMIN_PASSWORD");
        if (adminPassword == null || adminPassword.isBlank()) {
            log.info("DEV_ADMIN_PASSWORD not set; skipping dev admin user seeding.");
            return;
        }
        String adminEmail = "admin@goldenlife.local";
        String adminMobile = "9999999999";
        User admin = userRepository.findByEmail(adminEmail)
                .or(() -> userRepository.findByMobileNumber(adminMobile))
                .orElseGet(() -> {
                    User u = new User();
                    u.setFullName("Golden Life Dev Admin");
                    u.setEmail(adminEmail);
                    u.setMobileNumber(adminMobile);
                    u.setPasswordHash(passwordEncoder.encode(adminPassword));
                    u.setAccountStatus(UserStatus.ACTIVE);
                    u.setEmailVerified(true);
                    u.setMobileVerified(true);
                    return userRepository.save(u);
                });

        if (!userRoleRepository.existsByUser_UserIdAndRole_RoleId(admin.getUserId(), superAdmin.getRoleId())) {
            userRoleRepository.save(new UserRole(admin, superAdmin));
        }
        log.info("Ensured dev SUPER_ADMIN user exists (userId={})", admin.getUserId());
    }
}
