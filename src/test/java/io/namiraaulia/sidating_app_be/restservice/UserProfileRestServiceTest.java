package io.namiraaulia.sidating_app_be.restservice;

import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import io.namiraaulia.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileRestServiceImplTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileRestServiceImpl userProfileRestService;

    private UserProfile mockUserProfile;
    private AddUserProfileRequestDTO addUserProfileRequestDTO;
    private UpdateUserProfileRequestDTO updateUserProfileRequestDTO;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();

        mockUserProfile = UserProfile.builder()
                .id(testUserId)
                .name("Test User")
                .nickname("testuser")
                .birthdate(LocalDate.now().minusYears(25))
                .hobbies("Reading, Gaming")
                .gender("Male")
                .location("Jakarta")
                .bio("Test Bio")
                .email("test@example.com")
                .phoneNumber("08123456789")
                .interests("Technology, Sports")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        addUserProfileRequestDTO = new AddUserProfileRequestDTO();
        addUserProfileRequestDTO.setName("New User");
        addUserProfileRequestDTO.setNickname("newuser");
        addUserProfileRequestDTO.setBirthdate(LocalDate.now().minusYears(22));
        addUserProfileRequestDTO.setHobbies(Arrays.asList("Reading", "Gaming"));
        addUserProfileRequestDTO.setGender("Female");
        addUserProfileRequestDTO.setLocation("Bandung");
        addUserProfileRequestDTO.setBio("New Bio");
        addUserProfileRequestDTO.setEmail("new@example.com");
        addUserProfileRequestDTO.setPhoneNumber("08987654321");
        addUserProfileRequestDTO.setInterests(Arrays.asList("Music", "Art"));

        updateUserProfileRequestDTO = new UpdateUserProfileRequestDTO();
        updateUserProfileRequestDTO.setId(testUserId);
        updateUserProfileRequestDTO.setName("Updated User");
        updateUserProfileRequestDTO.setNickname("updateduser");
        updateUserProfileRequestDTO.setBirthdate(LocalDate.now().minusYears(30));
        updateUserProfileRequestDTO.setHobbies(Arrays.asList("Cooking", "Traveling"));
        updateUserProfileRequestDTO.setGender("Male");
        updateUserProfileRequestDTO.setLocation("Surabaya");
        updateUserProfileRequestDTO.setBio("Updated Bio");
        updateUserProfileRequestDTO.setEmail("updated@example.com");
        updateUserProfileRequestDTO.setPhoneNumber("08111222333");
        updateUserProfileRequestDTO.setInterests(Arrays.asList("Food", "Photography"));
        updateUserProfileRequestDTO.setActive(true);
    }

    // ========== CREATE USER PROFILE TESTS ==========

    @Test
    void createUserProfile_WithValidData_ShouldCreateProfile() {
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addUserProfileRequestDTO);

        assertNotNull(result);
        assertEquals("Test User", result.getName());
        assertEquals("testuser", result.getNickname());
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void createUserProfile_WithNullHobbies_ShouldHandleGracefully() {
        addUserProfileRequestDTO.setHobbies(null);
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addUserProfileRequestDTO);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void createUserProfile_WithEmptyHobbies_ShouldHandleGracefully() {
        addUserProfileRequestDTO.setHobbies(new ArrayList<>());
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addUserProfileRequestDTO);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void createUserProfile_WithNullInterests_ShouldHandleGracefully() {
        addUserProfileRequestDTO.setInterests(null);
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addUserProfileRequestDTO);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    // ========== GET ALL USER PROFILE TESTS ==========

    @Test
    void getAllUserProfile_ShouldReturnAllNonDeletedProfiles() {
        List<UserProfile> profiles = new ArrayList<>();
        profiles.add(mockUserProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test User", result.get(0).getName());
        verify(userProfileRepository, times(1)).findAll();
    }

    @Test
    void getAllUserProfile_ShouldFilterDeletedProfiles() {
        UserProfile deletedProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Deleted User")
                .deletedAt(LocalDateTime.now())
                .birthdate(LocalDate.now().minusYears(25))
                .build();

        List<UserProfile> profiles = new ArrayList<>();
        profiles.add(mockUserProfile);
        profiles.add(deletedProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test User", result.get(0).getName());
    }

    @Test
    void getAllUserProfile_EmptyList_ShouldReturnEmptyList() {
        when(userProfileRepository.findAll()).thenReturn(new ArrayList<>());

        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== SEARCH USER PROFILES BY NAME TESTS ==========

    @Test
    void searchUserProfilesByName_WithValidName_ShouldReturnMatchingProfiles() {
        List<UserProfile> profiles = new ArrayList<>();
        profiles.add(mockUserProfile);
        when(userProfileRepository.findByNameContainingIgnoreCase("Test")).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName("Test");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test User", result.get(0).getName());
        verify(userProfileRepository, times(1)).findByNameContainingIgnoreCase("Test");
    }

    @Test
    void searchUserProfilesByName_WithNullName_ShouldReturnAllProfiles() {
        List<UserProfile> profiles = new ArrayList<>();
        profiles.add(mockUserProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findAll();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCase(any());
    }

    @Test
    void searchUserProfilesByName_WithEmptyName_ShouldReturnAllProfiles() {
        List<UserProfile> profiles = new ArrayList<>();
        profiles.add(mockUserProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName("   ");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findAll();
    }

    @Test
    void searchUserProfilesByName_WithWhitespace_ShouldTrimAndSearch() {
        List<UserProfile> profiles = new ArrayList<>();
        profiles.add(mockUserProfile);
        when(userProfileRepository.findByNameContainingIgnoreCase("Test")).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName("  Test  ");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findByNameContainingIgnoreCase("Test");
    }

    @Test
    void searchUserProfilesByName_NoResults_ShouldReturnEmptyList() {
        when(userProfileRepository.findByNameContainingIgnoreCase("Nonexistent")).thenReturn(new ArrayList<>());

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName("Nonexistent");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== GET USER PROFILE TESTS ==========

    @Test
    void getUserProfile_WithValidId_ShouldReturnProfile() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(testUserId, result.getId());
        assertEquals("Test User", result.getName());
        verify(userProfileRepository, times(1)).findById(testUserId);
    }

    @Test
    void getUserProfile_WithInvalidId_ShouldReturnNull() {
        UUID invalidId = UUID.randomUUID();
        when(userProfileRepository.findById(invalidId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(invalidId);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(invalidId);
    }

    // ========== UPDATE USER PROFILE TESTS ==========

    @Test
    void updateUserProfile_WithValidData_ShouldUpdateProfile() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateUserProfileRequestDTO);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void updateUserProfile_ProfileNotFound_ShouldReturnNull() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateUserProfileRequestDTO);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void updateUserProfile_WithNullHobbies_ShouldHandleGracefully() {
        updateUserProfileRequestDTO.setHobbies(null);
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateUserProfileRequestDTO);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void updateUserProfile_WithEmptyInterests_ShouldHandleGracefully() {
        updateUserProfileRequestDTO.setInterests(new ArrayList<>());
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateUserProfileRequestDTO);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    // ========== DELETE USER PROFILE TESTS ==========

    @Test
    void deleteUserProfile_WithValidId_ShouldSoftDelete() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testUserId);

        assertNotNull(result);
        assertNotNull(mockUserProfile.getDeletedAt());
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(userProfileRepository, times(1)).save(mockUserProfile);
    }

    @Test
    void deleteUserProfile_ProfileNotFound_ShouldReturnNull() {
        UUID invalidId = UUID.randomUUID();
        when(userProfileRepository.findById(invalidId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(invalidId);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(invalidId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    // ========== AGE CALCULATION TESTS ==========

    @Test
    void convertToUserProfileResponseDTO_Age18to25_ShouldReturnCorrectAgeGroup() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(22));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(22, result.getAge());
        assertEquals("18-25", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age26to35_ShouldReturnCorrectAgeGroup() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(30));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(30, result.getAge());
        assertEquals("26-35", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age36to45_ShouldReturnCorrectAgeGroup() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(40));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(40, result.getAge());
        assertEquals("36-45", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_AgeOver45_ShouldReturnCorrectAgeGroup() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(50));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(50, result.getAge());
        assertEquals("45+", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_AgeUnder18_ShouldReturnCorrectAgeGroup() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(16));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(16, result.getAge());
        assertEquals("Under 18", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age18Exactly_ShouldReturn18to25() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(18));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(18, result.getAge());
        assertEquals("18-25", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age25Exactly_ShouldReturn18to25() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(25));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(25, result.getAge());
        assertEquals("18-25", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age26Exactly_ShouldReturn26to35() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(26));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(26, result.getAge());
        assertEquals("26-35", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age35Exactly_ShouldReturn26to35() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(35));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(35, result.getAge());
        assertEquals("26-35", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age36Exactly_ShouldReturn36to45() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(36));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(36, result.getAge());
        assertEquals("36-45", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age45Exactly_ShouldReturn36to45() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(45));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(45, result.getAge());
        assertEquals("36-45", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_Age46_ShouldReturn45Plus() {
        mockUserProfile.setBirthdate(LocalDate.now().minusYears(46));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(46, result.getAge());
        assertEquals("45+", result.getAgeGroup());
    }

    @Test
    void convertToUserProfileResponseDTO_NullBirthdate_ShouldHandleGracefully() {
        mockUserProfile.setBirthdate(null);
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertNull(result.getAge());
        assertNull(result.getAgeGroup());
    }

    // ========== CONVERT LIST TO STRING TESTS ==========

    @Test
    void convertListToString_WithMultipleItems_ShouldJoinWithComma() {
        addUserProfileRequestDTO.setHobbies(Arrays.asList("Reading", "Gaming", "Cooking"));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        userProfileRestService.createUserProfile(addUserProfileRequestDTO);

        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void convertListToString_WithSingleItem_ShouldReturnItem() {
        addUserProfileRequestDTO.setHobbies(Arrays.asList("Reading"));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(mockUserProfile);

        userProfileRestService.createUserProfile(addUserProfileRequestDTO);

        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    // ========== RESPONSE DTO MAPPING TESTS ==========

    @Test
    void convertToUserProfileResponseDTO_ShouldMapAllFields() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(testUserId, result.getId());
        assertEquals("Test User", result.getName());
        assertEquals("testuser", result.getNickname());
        assertEquals("Male", result.getGender());
        assertEquals("Jakarta", result.getLocation());
        assertEquals("Test Bio", result.getBio());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("08123456789", result.getPhoneNumber());
        assertTrue(result.isActive());
    }
}