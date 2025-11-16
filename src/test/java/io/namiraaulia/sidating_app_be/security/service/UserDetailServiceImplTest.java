package io.namiraaulia.sidating_app_be.security.service;

import io.namiraaulia.sidating_app_be.restdto.external.UserProfileDTO;
import io.namiraaulia.sidating_app_be.restservice.ExternalApiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserDetailsServiceImplTest {

    @Mock
    private ExternalApiService externalApiService;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private UserProfileDTO testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new UserProfileDTO();
        testUser.setUsername("namira");
        testUser.setRoleName("Admin");
    }

    @Test
    void testLoadUserByUsername_Success() {
        when(externalApiService.searchUserProfilesByName("namira"))
                .thenReturn(List.of(testUser));

        UserDetails userDetails = userDetailsService.loadUserByUsername("namira");

        assertNotNull(userDetails);
        assertEquals("namira", userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("Admin")));
    }

    @Test
    void testLoadUserByUsername_UserListEmpty_ThrowsException() {
        when(externalApiService.searchUserProfilesByName("unknown"))
                .thenReturn(Collections.emptyList());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("unknown")
        );

        assertTrue(exception.getMessage().contains("User unknown not found in BE-1 via search"));
    }

    @Test
    void testLoadUserByUsername_UserListNull_ThrowsException() {
        when(externalApiService.searchUserProfilesByName("ghost"))
                .thenReturn(null);

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("ghost")
        );

        assertTrue(exception.getMessage().contains("User ghost not found in BE-1 via search"));
    }

    @Test
    void testLoadUserByUsername_UserNotFoundInFilter_ThrowsException() {
        UserProfileDTO anotherUser = new UserProfileDTO();
        anotherUser.setUsername("someoneelse");
        anotherUser.setRoleName("User");

        when(externalApiService.searchUserProfilesByName("namira"))
                .thenReturn(List.of(anotherUser));

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("namira")
        );

        assertTrue(exception.getMessage().contains("User namira not found in search results"));
    }

    @Test
    void testLoadUserByUsername_NullRole_DefaultsToUser() {
        testUser.setRoleName(null);

        when(externalApiService.searchUserProfilesByName("namira"))
                .thenReturn(List.of(testUser));

        UserDetails userDetails = userDetailsService.loadUserByUsername("namira");

        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("User")));
    }
}
