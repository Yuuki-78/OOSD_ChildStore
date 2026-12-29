package com.oosd.childstore.config;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class DevelopmentManagerAccountInitializerTest {

    @Test
    void createsManagerWithConfiguredPasswordWhenMissing() {
        UserAccountManagement management = mock(UserAccountManagement.class);
        when(management.findByUsername("manager")).thenReturn(Optional.empty());

        DevelopmentManagerAccountInitializer initializer =
                new DevelopmentManagerAccountInitializer(management, "local-secret");

        initializer.initialize();

        verify(management).create(
                "manager",
                Password.UnencryptedPassword.of("local-secret"),
                Role.of("MANAGER"));
    }

    @Test
    void skipsCreationWhenPasswordIsBlank() {
        UserAccountManagement management = mock(UserAccountManagement.class);
        DevelopmentManagerAccountInitializer initializer =
                new DevelopmentManagerAccountInitializer(management, " ");

        initializer.initialize();

        verifyNoInteractions(management);
    }

    @Test
    void doesNotChangeExistingManagerAccount() {
        UserAccountManagement management = mock(UserAccountManagement.class);
        when(management.findByUsername("manager"))
                .thenReturn(Optional.of(mock(UserAccount.class)));
        DevelopmentManagerAccountInitializer initializer =
                new DevelopmentManagerAccountInitializer(management, "local-secret");

        initializer.initialize();

        verify(management).findByUsername("manager");
        verifyNoMoreInteractions(management);
    }
}
