package com.wissensalt.test.sar;

import com.wissensalt.test.sar.AppAuditorAware;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AppAuditorAwareTest {

    @Mock
    private Authentication authentication;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private AppAuditorAware appAuditorAware;

    @BeforeEach
    void setup() {
        SecurityContextHolder.setContext(new SecurityContextHolder());
    }

    @Test
    void testGetCurrentAuditor_LoggedInUser() {
        // Arrange
        when(authentication.getName()).thenReturn("logged_in_user");
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);

        // Act
        Optional<String> auditor = appAuditorAware.getCurrentAuditor();

        // Assert
        assertEquals("logged_in_user", auditor.get());
    }

    @Test
    void testGetCurrentAuditor_PublicUser() {
        // Arrange
        when(SecurityContextHolder.getContext().getAuthentication()).thenThrow(new Exception());

        // Act
        Optional<String> auditor = appAuditorAware.getCurrentAuditor();

        // Assert
        assertEquals("PUBLIC_USER", auditor.get());
    }

    @Test
    void testGetCurrentAuditor_NullAuthentication() {
        // Arrange
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(null);

        // Act
        Optional<String> auditor = appAuditorAware.getCurrentAuditor();

        // Assert
        assertEquals("PUBLIC_USER", auditor.get());
    }

    @Test
    void testGetCurrentAuditor_NullUserDetails() {
        // Arrange
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(null);

        // Act
        Optional<String> auditor = appAuditorAware.getCurrentAuditor();

        // Assert
        assertEquals("PUBLIC_USER", auditor.get());
    }
}