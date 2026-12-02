package com.campusconnect.config;

import com.campusconnect.model.User;
import com.campusconnect.model.UserRole;
import com.campusconnect.model.UserRoleType;
import com.campusconnect.repositories.user.UserRepository;
import com.campusconnect.repositories.user.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapTest {
    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

    @BeforeEach
    void setUp() {
        when(userRoleRepository.existsByRoleName(UserRoleType.ADMIN)).thenReturn(false);
    }

    @Test
    void createsInitialAdminWithNormalizedEmailAndEncodedPassword() {
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secure-password")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AdminBootstrap bootstrap = new AdminBootstrap(
                userRepository,
                userRoleRepository,
                passwordEncoder,
                " Admin@Example.com ",
                "secure-password");

        bootstrap.run(null);

        var userCaptor = org.mockito.ArgumentCaptor.forClass(User.class);
        var roleCaptor = org.mockito.ArgumentCaptor.forClass(UserRole.class);
        verify(userRepository).save(userCaptor.capture());
        verify(userRoleRepository).save(roleCaptor.capture());
        assertEquals("admin@example.com", userCaptor.getValue().getEmail());
        assertEquals("encoded-password", userCaptor.getValue().getPasswordHash());
        assertEquals(UserRoleType.ADMIN, roleCaptor.getValue().getRoleName());
        assertEquals(userCaptor.getValue(), roleCaptor.getValue().getUser());
    }

    @Test
    void skipsBootstrapOnceAnAdminRoleAlreadyExists() {
        when(userRoleRepository.existsByRoleName(UserRoleType.ADMIN)).thenReturn(true);
        AdminBootstrap bootstrap = new AdminBootstrap(
                userRepository, userRoleRepository, passwordEncoder, "", "");

        bootstrap.run(null);

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void refusesToStartWithoutCredentialsWhenNoAdminExists() {
        AdminBootstrap bootstrap = new AdminBootstrap(
                userRepository, userRoleRepository, passwordEncoder, "", "");

        assertThrows(IllegalStateException.class, () -> bootstrap.run(null));

        verify(userRepository, never()).save(any(User.class));
        verify(userRoleRepository, never()).save(any(UserRole.class));
    }
}
