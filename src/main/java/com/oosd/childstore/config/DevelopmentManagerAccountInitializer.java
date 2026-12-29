package com.oosd.childstore.config;

import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Tạo tài khoản quản lý phát triển khi mật khẩu được cấu hình cục bộ.
 */
@Component
@Profile("!test")
public class DevelopmentManagerAccountInitializer {

    private static final Logger LOG =
            LoggerFactory.getLogger(DevelopmentManagerAccountInitializer.class);
    private static final String MANAGER_USERNAME = "manager";

    private final UserAccountManagement userAccountManagement;
    private final String managerPassword;

    public DevelopmentManagerAccountInitializer(
            UserAccountManagement userAccountManagement,
            @Value("${CHILDSTORE_SEED_MANAGER_PASSWORD:}") String managerPassword) {
        this.userAccountManagement = userAccountManagement;
        this.managerPassword = managerPassword;
    }

    /**
     * Tạo tài khoản quản lý nếu có mật khẩu cấu hình và username chưa tồn tại.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        if (managerPassword.isBlank()) {
            LOG.info("Skipping development manager account seed; no password is configured.");
            return;
        }

        if (userAccountManagement.findByUsername(MANAGER_USERNAME).isPresent()) {
            LOG.info("Skipping development manager account seed; username already exists.");
            return;
        }

        userAccountManagement.create(
                MANAGER_USERNAME,
                Password.UnencryptedPassword.of(managerPassword),
                Role.of("MANAGER"));
        LOG.info("Created development manager account '{}'.", MANAGER_USERNAME);
    }
}
