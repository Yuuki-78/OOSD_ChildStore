package com.oosd.childstore.config;

import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Khởi tạo tài khoản quản lý và nhân viên phát triển theo cấu hình môi trường.
 */
@Component
@Profile("!test")
public class UserAccountDataInitializer {

    private static final Logger LOG =
            LoggerFactory.getLogger(UserAccountDataInitializer.class);

    private final UserAccountManagement userAccountManagement;
    private final String managerPassword;
    private final String staffPassword;

    public UserAccountDataInitializer(
            UserAccountManagement userAccountManagement,
            @Value("${CHILDSTORE_SEED_MANAGER_PASSWORD:}") String managerPassword,
            @Value("${CHILDSTORE_SEED_STAFF_PASSWORD:}") String staffPassword) {
        this.userAccountManagement = userAccountManagement;
        this.managerPassword = managerPassword;
        this.staffPassword = staffPassword;
    }

    /**
     * Tạo tài khoản còn thiếu mà không ghi đè tài khoản đã tồn tại.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        seedAccount("manager", managerPassword, "MANAGER");
        seedAccount("staff", staffPassword, "STAFF");
    }

    private void seedAccount(String username, String password, String role) {
        if (password == null || password.isBlank()) {
            LOG.info("Skipping {} account seed; no password is configured.", username);
            return;
        }
        if (userAccountManagement.findByUsername(username).isPresent()) {
            LOG.info("Skipping {} account seed; username already exists.", username);
            return;
        }
        userAccountManagement.create(
                username,
                Password.UnencryptedPassword.of(password),
                Role.of(role));
        LOG.info("Created development account '{}'.", username);
    }
}
