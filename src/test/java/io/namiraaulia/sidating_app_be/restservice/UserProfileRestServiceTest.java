package io.namiraaulia.sidating_app_be.restservice;

import io.namiraaulia.sidating_app_be.model.Role;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.RoleRepository;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import io.namiraaulia.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import io.namiraaulia.sidating_app_be.security.jwt.JwtUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileRestServiceImplTest {

    @Mock private UserProfileRepository userProfileRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtils jwtUtils;
    
    @InjectMocks private UserProfileRestServiceImpl userProfileService;

    private UserProfile mockUser;
    private UserProfile mockAdmin;
    private Role userRole;
    private Role adminRole;
    private UUID testUserId;
    private UUID testAdminId;
    private String mockUsername = "testuser";
    private String mockAdminUsername = "admin";

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testAdminId = UUID.randomUUID();

        // Setup roles
        userRole = new Role();
        userRole.setRoleName("User");

        adminRole = new Role();
        adminRole.setRoleName("Admin");

        // Setup mock user
        mockUser = UserProfile.builder()
                .id(testUserId)
                .username(mockUsername)
                .password("hashedPassword")
                .name("Test User")
                .nickname("testuser")
                .email("test@example.com")
                .phoneNumber("08123456789")
                .birthdate(LocalDate.of(1995, 5, 15))
                .gender("Male")
                .location("Jakarta")
                .bio("Test bio")
                .hobbies("Reading, Gaming")
                .interests("Technology, Sports")
                .role(userRole)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Setup mock admin
        mockAdmin = UserProfile.builder()
                .id(testAdminId)
                .username(mockAdminUsername)
                .password("hashedPassword")
                .name("Admin User")
                .nickname("admin")
                .email("admin@example.com")
                .phoneNumber("08111111111")
                .role(adminRole)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ==================== HASH PASSWORD ====================

    @Test
    void hashPassword_shouldReturnEncodedPassword() {
        // Given
        String plainPassword = "password123";
        String encodedPassword = "encodedPassword123";
        when(passwordEncoder.encode(plainPassword)).thenReturn(encodedPassword);

        // When
        String result = userProfileService.hashPassword(plainPassword);

        // Then
        assertEquals(encodedPassword, result);
        verify(passwordEncoder, times(1)).encode(plainPassword);
    }

    // ==================== CREATE USER PROFILE ====================

    @Test
    void createUserProfile_shouldCreateSuccessfully() {
        // Given
        AddUserProfileRequestDTO dto = new AddUserProfileRequestDTO();
        dto.setUsername("newuser");
        dto.setPassword("password123");
        dto.setRoleName("User");
        dto.setName("New User");
        dto.setNickname("newuser");
        dto.setEmail("newuser@example.com");
        dto.setPhoneNumber("08123456789");
        dto.setBirthdate(LocalDate.of(2000, 1, 1));
        dto.setGender("Male");
        dto.setLocation("Jakarta");
        dto.setBio("New bio");
        dto.setHobbies(Arrays.asList("Reading", "Gaming"));
        dto.setInterests(Arrays.asList("Technology"));
        dto.setActive(true);

        when(userProfileRepository.findByUsername("newuser")).thenReturn(null);
        when(roleRepository.findByRoleName("User")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> {
            UserProfile user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });

        // When
        UserProfileResponseDTO result = userProfileService.createUserProfile(dto);

        // Then
        assertNotNull(result);
        assertEquals("newuser", result.getUsername());
        assertEquals("New User", result.getName());
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void createUserProfile_shouldThrowExceptionWhenUsernameExists() {
        // Given
        AddUserProfileRequestDTO dto = new AddUserProfileRequestDTO();
        dto.setUsername("testuser");
        dto.setPassword("password123");

        when(userProfileRepository.findByUsername("testuser")).thenReturn(mockUser);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> userProfileService.createUserProfile(dto));
        assertTrue(exception.getMessage().contains("Username sudah digunakan"));
    }

    @Test
    void createUserProfile_shouldThrowExceptionWhenRoleNotFound() {
        // Given
        AddUserProfileRequestDTO dto = new AddUserProfileRequestDTO();
        dto.setUsername("newuser");
        dto.setPassword("password123");
        dto.setRoleName("InvalidRole");

        when(userProfileRepository.findByUsername("newuser")).thenReturn(null);
        when(roleRepository.findByRoleName("InvalidRole")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class, 
            () -> userProfileService.createUserProfile(dto));
    }

    @Test
    void createUserProfile_shouldThrowExceptionWhenPasswordEmpty() {
        // Given
        AddUserProfileRequestDTO dto = new AddUserProfileRequestDTO();
        dto.setUsername("newuser");
        dto.setPassword("");
        dto.setRoleName("User");

        when(userProfileRepository.findByUsername("newuser")).thenReturn(null);
        when(roleRepository.findByRoleName("User")).thenReturn(Optional.of(userRole));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> userProfileService.createUserProfile(dto));
        assertTrue(exception.getMessage().contains("Password is required"));
    }

    @Test
    void createUserProfile_shouldThrowExceptionWhenPasswordNull() {
        // Given
        AddUserProfileRequestDTO dto = new AddUserProfileRequestDTO();
        dto.setUsername("newuser");
        dto.setPassword(null);
        dto.setRoleName("User");

        when(userProfileRepository.findByUsername("newuser")).thenReturn(null);
        when(roleRepository.findByRoleName("User")).thenReturn(Optional.of(userRole));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> userProfileService.createUserProfile(dto));
        assertTrue(exception.getMessage().contains("Password is required"));
    }

    // ==================== GET ALL USER PROFILES ====================

    @Test
    void getAllUserProfile_adminCanGetAllProfiles() {
        // Given
        when(jwtUtils.getCurrentUsername()).thenReturn(mockAdminUsername);
        when(userProfileRepository.findByUsername(mockAdminUsername)).thenReturn(mockAdmin);
        when(userProfileRepository.findAll()).thenReturn(Arrays.asList(mockUser, mockAdmin));

        // When
        List<UserProfileResponseDTO> result = userProfileService.getAllUserProfile();

        // Then
        assertEquals(2, result.size());
        verify(userProfileRepository, times(1)).findAll();
    }

    @Test
    void getAllUserProfile_nonAdminShouldThrowException() {
        // Given
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When & Then
        assertThrows(SecurityException.class, 
            () -> userProfileService.getAllUserProfile());
    }

    // ==================== SEARCH USER PROFILES ====================

    @Test
    void searchUserProfilesByName_shouldReturnMatchingProfiles() {
        // Given
        when(userProfileRepository.findByNameContainingIgnoreCase("Test"))
                .thenReturn(Arrays.asList(mockUser));

        // When
        List<UserProfileResponseDTO> result = userProfileService.searchUserProfilesByName("Test");

        // Then
        assertEquals(1, result.size());
        assertEquals("Test User", result.get(0).getName());
    }

    @Test
    void searchUserProfilesByName_shouldReturnAllWhenSearchEmpty() {
        // Given
        when(userProfileRepository.findAll()).thenReturn(Arrays.asList(mockUser, mockAdmin));

        // When
        List<UserProfileResponseDTO> result = userProfileService.searchUserProfilesByName("");

        // Then
        assertEquals(2, result.size());
        verify(userProfileRepository, times(1)).findAll();
    }

    @Test
    void searchUserProfilesByName_shouldReturnAllWhenSearchNull() {
        // Given
        when(userProfileRepository.findAll()).thenReturn(Arrays.asList(mockUser, mockAdmin));

        // When
        List<UserProfileResponseDTO> result = userProfileService.searchUserProfilesByName(null);

        // Then
        assertEquals(2, result.size());
        verify(userProfileRepository, times(1)).findAll();
    }

    // ==================== GET USER PROFILE ====================

    @Test
    void getUserProfile_ownerCanViewOwnProfile() {
        // Given
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertNotNull(result);
        assertEquals(testUserId, result.getId());
        assertEquals("Test User", result.getName());
    }

    @Test
    void getUserProfile_adminCanViewAnyProfile() {
        // Given
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockAdminUsername);
        when(userProfileRepository.findByUsername(mockAdminUsername)).thenReturn(mockAdmin);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertNotNull(result);
        assertEquals(testUserId, result.getId());
    }

    @Test
    void getUserProfile_nonOwnerNonAdminCannotView() {
        // Given
        UserProfile otherUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .username("otheruser")
                .role(userRole)
                .build();

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn("otheruser");
        when(userProfileRepository.findByUsername("otheruser")).thenReturn(otherUser);

        // When & Then
        assertThrows(SecurityException.class, 
            () -> userProfileService.getUserProfile(testUserId));
    }

    @Test
    void getUserProfile_shouldReturnNullWhenNotFound() {
        // Given
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertNull(result);
    }

    // ==================== UPDATE USER PROFILE ====================

    @Test
    void updateUserProfile_ownerCanUpdateOwnProfile() {
        // Given
        UpdateUserProfileRequestDTO dto = new UpdateUserProfileRequestDTO();
        dto.setId(testUserId);
        dto.setUsername("testuser");
        // dto.setRoleName("User");
        dto.setName("Updated Name");
        dto.setNickname("updated");
        dto.setEmail("updated@example.com");
        dto.setPhoneNumber("08999999999");
        dto.setBirthdate(LocalDate.of(1995, 5, 15));
        dto.setGender("Male");
        dto.setLocation("Bandung");
        dto.setBio("Updated bio");
        dto.setHobbies(Arrays.asList("Coding"));
        dto.setInterests(Arrays.asList("AI"));
        dto.setActive(true);

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(userProfileRepository.findByUsername("testuser")).thenReturn(mockUser);
        when(roleRepository.findByRoleName("User")).thenReturn(Optional.of(userRole));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        UserProfileResponseDTO result = userProfileService.updateUserProfile(dto);

        // Then
        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void updateUserProfile_adminCanUpdateAnyProfile() {
        // Given
        UpdateUserProfileRequestDTO dto = new UpdateUserProfileRequestDTO();
        dto.setId(testUserId);
        dto.setUsername("testuser");
        // dto.setRoleName("User");
        dto.setName("Admin Updated");
        dto.setNickname("adminupdated");
        dto.setEmail("test@example.com");
        dto.setPhoneNumber("08123456789");
        dto.setActive(true);

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockAdminUsername);
        when(userProfileRepository.findByUsername(mockAdminUsername)).thenReturn(mockAdmin);
        when(userProfileRepository.findByUsername("testuser")).thenReturn(mockUser);
        when(roleRepository.findByRoleName("User")).thenReturn(Optional.of(userRole));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        UserProfileResponseDTO result = userProfileService.updateUserProfile(dto);

        // Then
        assertNotNull(result);
        assertEquals("Admin Updated", result.getName());
    }

    @Test
    void updateUserProfile_shouldUpdatePasswordWhenProvided() {
        // Given
        UpdateUserProfileRequestDTO dto = new UpdateUserProfileRequestDTO();
        dto.setId(testUserId);
        dto.setUsername("testuser");
        // dto.setRoleName("User");
        dto.setName("Test User");
        dto.setNickname("testuser");
        dto.setEmail("test@example.com");
        dto.setPhoneNumber("08123456789");
        dto.setPassword("newpassword");
        dto.setActive(true);

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(userProfileRepository.findByUsername("testuser")).thenReturn(mockUser);
        when(roleRepository.findByRoleName("User")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("newpassword")).thenReturn("newHashedPassword");
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        UserProfileResponseDTO result = userProfileService.updateUserProfile(dto);

        // Then
        assertNotNull(result);
        verify(passwordEncoder, times(1)).encode("newpassword");
    }

    @Test
    void updateUserProfile_shouldThrowExceptionWhenUsernameExists() {
        // Given
        UserProfile anotherUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .username("existinguser")
                .role(userRole)
                .build();

        UpdateUserProfileRequestDTO dto = new UpdateUserProfileRequestDTO();
        dto.setId(testUserId);
        dto.setUsername("existinguser");
        // dto.setRoleName("User");
        dto.setName("Test User");
        dto.setNickname("testuser");
        dto.setEmail("test@example.com");
        dto.setPhoneNumber("08123456789");
        dto.setActive(true);

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(userProfileRepository.findByUsername("existinguser")).thenReturn(anotherUser);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> userProfileService.updateUserProfile(dto));
        assertTrue(exception.getMessage().contains("Username sudah digunakan"));
    }

    @Test
    void updateUserProfile_shouldThrowExceptionWhenNotAuthorized() {
        // Given
        UserProfile otherUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .username("otheruser")
                .role(userRole)
                .build();

        UpdateUserProfileRequestDTO dto = new UpdateUserProfileRequestDTO();
        dto.setId(testUserId);
        dto.setUsername("testuser");
        // dto.setRoleName("User");
        dto.setName("Test User");
        dto.setNickname("testuser");
        dto.setEmail("test@example.com");
        dto.setPhoneNumber("08123456789");
        dto.setActive(true);

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn("otheruser");
        when(userProfileRepository.findByUsername("otheruser")).thenReturn(otherUser);

        // When & Then
        assertThrows(SecurityException.class, 
            () -> userProfileService.updateUserProfile(dto));
    }

    @Test
    void updateUserProfile_shouldThrowExceptionWhenUserNotFound() {
        // Given
        UpdateUserProfileRequestDTO dto = new UpdateUserProfileRequestDTO();
        dto.setId(testUserId);

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class, 
            () -> userProfileService.updateUserProfile(dto));
    }

    @Test
    void updateUserProfile_shouldThrowExceptionWhenRoleNotFound() {
        // Given
        UpdateUserProfileRequestDTO dto = new UpdateUserProfileRequestDTO();
        dto.setId(testUserId);
        dto.setUsername("testuser");
        // dto.setRoleName("InvalidRole");
        dto.setName("Test User");
        dto.setNickname("testuser");
        dto.setEmail("test@example.com");
        dto.setPhoneNumber("08123456789");
        dto.setActive(true);

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(userProfileRepository.findByUsername("testuser")).thenReturn(mockUser);
        when(roleRepository.findByRoleName("InvalidRole")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, 
            () -> userProfileService.updateUserProfile(dto));
    }

    // ==================== DELETE USER PROFILE ====================

    @Test
    void deleteUserProfile_adminCanDeleteProfile() {
        // Given
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockAdminUsername);
        when(userProfileRepository.findByUsername(mockAdminUsername)).thenReturn(mockAdmin);
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        UserProfileResponseDTO result = userProfileService.deleteUserProfile(testUserId);

        // Then
        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(argThat(user -> user.getDeletedAt() != null));
    }

    @Test
    void deleteUserProfile_nonAdminCannotDelete() {
        // Given
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When & Then
        assertThrows(SecurityException.class, 
            () -> userProfileService.deleteUserProfile(testUserId));
    }

    @Test
    void deleteUserProfile_shouldReturnNullWhenNotFound() {
        // Given
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        // When
        UserProfileResponseDTO result = userProfileService.deleteUserProfile(testUserId);

        // Then
        assertNull(result);
    }

    // ==================== AGE GROUP CALCULATIONS ====================

    @Test
    void convertToUserProfileResponseDTO_shouldCalculateAge18to25() {
        // Given
        mockUser.setBirthdate(LocalDate.now().minusYears(20));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertEquals(20, result.getAge());
        assertEquals("18-25", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_shouldCalculateAge26to35() {
        // Given
        mockUser.setBirthdate(LocalDate.now().minusYears(30));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertEquals(30, result.getAge());
        assertEquals("26-35", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_shouldCalculateAge36to45() {
        // Given
        mockUser.setBirthdate(LocalDate.now().minusYears(40));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertEquals(40, result.getAge());
        assertEquals("36-45", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_shouldCalculateAge45Plus() {
        // Given
        mockUser.setBirthdate(LocalDate.now().minusYears(50));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertEquals(50, result.getAge());
        assertEquals("45+", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_shouldCalculateAgeUnder18() {
        // Given
        mockUser.setBirthdate(LocalDate.now().minusYears(15));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertEquals(15, result.getAge());
        assertEquals("Under 18", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_shouldHandleNullBirthdate() {
        // Given
        mockUser.setBirthdate(null);
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertNull(result.getAge());
        assertNull(result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_shouldHandleNullRole() {
        // Given
        mockUser.setRole(null);
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockAdminUsername);
        when(userProfileRepository.findByUsername(mockAdminUsername)).thenReturn(mockAdmin);

        // When
        UserProfileResponseDTO result = userProfileService.getUserProfile(testUserId);

        // Then
        assertNull(result.getRoleName());
    }

    // ==================== AUTHENTICATION HELPER ====================

    @Test
    void getAuthenticatedUser_shouldThrowExceptionWhenUserNotFound() {
        // Given
        when(jwtUtils.getCurrentUsername()).thenReturn("nonexistent");
        when(userProfileRepository.findByUsername("nonexistent")).thenReturn(null);

        // When & Then
        assertThrows(UsernameNotFoundException.class, 
            () -> userProfileService.getAllUserProfile());
    }
}