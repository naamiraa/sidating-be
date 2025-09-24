package io.namiraaulia.sidating_app_be.service;

import io.namiraaulia.sidating_app_be.dto.user.CreateUserDto;
import io.namiraaulia.sidating_app_be.dto.user.ReadUserProfileDto;
import io.namiraaulia.sidating_app_be.dto.user.UpdateUserDto;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileServiceImpl service;

    private UserProfile user1, user2, user3;
    private UUID user1Id, user2Id, user3Id;
    private CreateUserDto createUserDto;
    private UpdateUserDto updateUserDto;

    @BeforeEach
    void setup() {
        user1Id = UUID.randomUUID();
        user2Id = UUID.randomUUID();
        user3Id = UUID.randomUUID();

        user1 = UserProfile.builder()
                .id(user1Id)
                .name("John Doe")
                .nickname("johndoe")
                .gender("MALE")
                .birthdate(LocalDate.of(1995, 5, 15))
                .email("john@example.com")
                .phoneNumber("081234567890")
                .location("Jakarta")
                .bio("Hello world")
                .hobbies("reading")
                .interests("tech")
                .createdAt(LocalDateTime.now().minusDays(5))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .build();

        user2 = UserProfile.builder()
                .id(user2Id)
                .name("Jane Smith")
                .nickname("janesmith")
                .gender("FEMALE")
                .birthdate(LocalDate.of(1990, 3, 20))
                .email("jane@example.com")
                .phoneNumber("081234567891")
                .location("Bandung")
                .bio("Nice to meet you")
                .hobbies("cooking")
                .interests("food")
                .createdAt(LocalDateTime.now().minusDays(10))
                .updatedAt(LocalDateTime.now().minusDays(2))
                .build();

        user3 = UserProfile.builder()
                .id(user3Id)
                .name("Bob Wilson")
                .nickname("bobwilson")
                .gender("MALE")
                .birthdate(LocalDate.of(1985, 12, 10))
                .email("bob@example.com")
                .phoneNumber("081234567892")
                .location("Surabaya")
                .bio("Adventure seeker")
                .hobbies("hiking")
                .interests("nature")
                .createdAt(LocalDateTime.now().minusDays(15))
                .updatedAt(LocalDateTime.now().minusDays(3))
                .build();

        createUserDto = CreateUserDto.builder()
                .name("New User")
                .nickname("newuser")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .email("newuser@example.com")
                .phoneNumber("081234567893")
                .location("Yogyakarta")
                .bio("New member")
                .hobbies("music")
                .interests("art")
                .build();

        updateUserDto = UpdateUserDto.builder()
                .id(user1Id)
                .name("Updated John")
                .nickname("updatedjohn")
                .gender("MALE")
                .birthdate(LocalDate.of(1995, 5, 15))
                .email("updatedjohn@example.com")
                .phoneNumber("081234567894")
                .location("Jakarta Barat")
                .bio("Updated bio")
                .hobbies("reading")
                .interests("literature")
                .active(true)
                .build();
    }

    // Test createUserProfile
    @Test
    void testCreateUserProfile_Success() {
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(user1);

        UserProfile result = service.createUserProfile(createUserDto);

        assertNotNull(result);
        assertEquals(user1.getName(), result.getName());
        assertEquals(user1.getGender(), result.getGender());
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    // Test getAllUserProfile
    @Test
    void testGetAllUserProfile_Success() {
        List<UserProfile> expectedUsers = Arrays.asList(user1, user2, user3);
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(expectedUsers);

        List<UserProfile> result = service.getAllUserProfile();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedUsers, result);
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    void testGetAllUserProfile_EmptyList() {
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(Collections.emptyList());

        List<UserProfile> result = service.getAllUserProfile();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
    }

    // Test getUserProfile
    @Test
    void testGetUserProfile_Success() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1));

        UserProfile result = service.getUserProfile(user1Id);

        assertNotNull(result);
        assertEquals(user1Id, result.getId());
        assertEquals("John Doe", result.getName());
        verify(userProfileRepository, times(1)).findById(user1Id);
    }

    @Test
    void testGetUserProfile_NotFound() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.empty());

        UserProfile result = service.getUserProfile(user1Id);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(user1Id);
    }

    // Test updateUserProfile
    @Test
    void testUpdateUserProfile_Success() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfile result = service.updateUserProfile(updateUserDto);

        assertNotNull(result);
        assertEquals("Updated John", result.getName());
        assertEquals("updatedjohn", result.getNickname());
        assertEquals("updatedjohn@example.com", result.getEmail());
        assertTrue(result.isActive());
        verify(userProfileRepository, times(1)).findById(user1Id);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testUpdateUserProfile_UserNotFound() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.empty());

        UserProfile result = service.updateUserProfile(updateUserDto);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(user1Id);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    // Test deleteProfile
    @Test
    void testDeleteProfile_Success() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfile result = service.deleteProfile(user1Id);

        assertNotNull(result);
        assertNotNull(result.getDeletedAt());
        verify(userProfileRepository, times(1)).findById(user1Id);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testDeleteProfile_UserNotFound() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.empty());

        UserProfile result = service.deleteProfile(user1Id);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(user1Id);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    // Test getRandomMatchScore
    @Test
    void testGetRandomMatchScore_DifferentGenders() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1)); // MALE
        when(userProfileRepository.findById(user2Id)).thenReturn(Optional.of(user2)); // FEMALE

        int score = service.getRandomMatchScore(user1Id, user2Id);

        assertTrue(score >= 50 && score <= 100);
        verify(userProfileRepository, times(1)).findById(user1Id);
        verify(userProfileRepository, times(1)).findById(user2Id);
    }

    @Test
    void testGetRandomMatchScore_SameGenders() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1)); // MALE
        when(userProfileRepository.findById(user3Id)).thenReturn(Optional.of(user3)); // MALE

        int score = service.getRandomMatchScore(user1Id, user3Id);

        assertTrue(score >= 0 && score <= 50);
        verify(userProfileRepository, times(1)).findById(user1Id);
        verify(userProfileRepository, times(1)).findById(user3Id);
    }

    @Test
    void testGetRandomMatchScore_NullParameters() {
        assertEquals(-1, service.getRandomMatchScore(null, user2Id));
        assertEquals(-1, service.getRandomMatchScore(user1Id, null));
        assertEquals(-1, service.getRandomMatchScore(null, null));
    }

    @Test
    void testGetRandomMatchScore_SameUser() {
        assertEquals(-1, service.getRandomMatchScore(user1Id, user1Id));
    }

    @Test
    void testGetRandomMatchScore_UserNotFound() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.empty());
        when(userProfileRepository.findById(user2Id)).thenReturn(Optional.of(user2));

        assertEquals(-1, service.getRandomMatchScore(user1Id, user2Id));

        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1));
        when(userProfileRepository.findById(user2Id)).thenReturn(Optional.empty());

        assertEquals(-1, service.getRandomMatchScore(user1Id, user2Id));
    }

    // Test getMatchMessage
    @Test
    void testGetMatchMessage_SetilarTeman() {
        assertEquals("Sebatas Teman", service.getMatchMessage(25));
        assertEquals("Sebatas Teman", service.getMatchMessage(50));
        assertEquals("Sebatas Teman", service.getMatchMessage(0));
    }

    @Test
    void testGetMatchMessage_TemanSejati() {
        assertEquals("Teman Sejati", service.getMatchMessage(51));
        assertEquals("Teman Sejati", service.getMatchMessage(65));
        assertEquals("Teman Sejati", service.getMatchMessage(70));
    }

    @Test
    void testGetMatchMessage_Cocok() {
        assertEquals("Cocok", service.getMatchMessage(71));
        assertEquals("Cocok", service.getMatchMessage(85));
        assertEquals("Cocok", service.getMatchMessage(90));
    }

    @Test
    void testGetMatchMessage_CintaAbadi() {
        assertEquals("Cinta Abadi", service.getMatchMessage(91));
        assertEquals("Cinta Abadi", service.getMatchMessage(95));
        assertEquals("Cinta Abadi", service.getMatchMessage(100));
    }

    // Test getMatchImage
    @Test
    void testGetMatchImage_SetilarTeman() {
        String expected = "https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg";
        assertEquals(expected, service.getMatchImage(25));
        assertEquals(expected, service.getMatchImage(50));
    }

    @Test
    void testGetMatchImage_TemanSejati() {
        String expected = "https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg";
        assertEquals(expected, service.getMatchImage(65));
        assertEquals(expected, service.getMatchImage(70));
    }

    @Test
    void testGetMatchImage_Cocok() {
        String expected = "https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg";
        assertEquals(expected, service.getMatchImage(85));
        assertEquals(expected, service.getMatchImage(90));
    }

    @Test
    void testGetMatchImage_CintaAbadi() {
        String expected = "https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg";
        assertEquals(expected, service.getMatchImage(95));
        assertEquals(expected, service.getMatchImage(100));
    }

    // Test getAllUserProfileDto
    @Test
    void testGetAllUserProfileDto_Success() {
        List<UserProfile> userProfiles = Arrays.asList(user1, user2);
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(userProfiles);

        List<ReadUserProfileDto> result = service.getAllUserProfileDto();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    void testGetAllUserProfileDto_EmptyList() {
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(Collections.emptyList());

        List<ReadUserProfileDto> result = service.getAllUserProfileDto();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
    }

    // Test getUserProfileDto
    @Test
    void testGetUserProfileDto_Success() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1));

        ReadUserProfileDto result = service.getUserProfileDto(user1Id);

        assertNotNull(result);
        assertEquals(user1Id, result.getId());
        assertEquals("John Doe", result.getName());
        assertNotNull(result.getAge());
        assertNotNull(result.getAgeGroup());
        verify(userProfileRepository, times(1)).findById(user1Id);
    }

    @Test
    void testGetUserProfileDto_UserNotFound() {
        when(userProfileRepository.findById(user1Id)).thenReturn(Optional.empty());

        ReadUserProfileDto result = service.getUserProfileDto(user1Id);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(user1Id);
    }

    // Test calculateAge
    @Test
    void testCalculateAge_Success() {
        LocalDate birthdate = LocalDate.of(1995, 5, 15);
        Integer age = service.calculateAge(birthdate);
        
        assertNotNull(age);
        assertTrue(age >= 28 && age <= 30); 
    }

    @Test
    void testCalculateAge_NullBirthdate() {
        Integer age = service.calculateAge(null);
        assertNull(age);
    }

    @Test
    void testCalculateAge_FutureBirthdate() {
        LocalDate futureBirthdate = LocalDate.now().plusYears(1);
        Integer age = service.calculateAge(futureBirthdate);
        
        assertNotNull(age);
        assertTrue(age < 0);
    }

    // Test getAgeGroup
    @Test
    void testGetAgeGroup_18to25() {
        assertEquals("18-25", service.getAgeGroup(18));
        assertEquals("18-25", service.getAgeGroup(22));
        assertEquals("18-25", service.getAgeGroup(25));
    }

    @Test
    void testGetAgeGroup_26to35() {
        assertEquals("26-35", service.getAgeGroup(26));
        assertEquals("26-35", service.getAgeGroup(30));
        assertEquals("26-35", service.getAgeGroup(35));
    }

    @Test
    void testGetAgeGroup_36to45() {
        assertEquals("36-45", service.getAgeGroup(36));
        assertEquals("36-45", service.getAgeGroup(40));
        assertEquals("36-45", service.getAgeGroup(45));
    }

    @Test
    void testGetAgeGroup_Over45() {
        assertEquals("45+", service.getAgeGroup(46));
        assertEquals("45+", service.getAgeGroup(50));
        assertEquals("45+", service.getAgeGroup(70));
    }

    @Test
    void testGetAgeGroup_Under18() {
        assertEquals("Under 18", service.getAgeGroup(5));
        assertEquals("Under 18", service.getAgeGroup(10));
        assertEquals("Under 18", service.getAgeGroup(17));
    }

    @Test
    void testGetAgeGroup_NullAge() {
        assertEquals("Unknown", service.getAgeGroup(null));
    }

    // Test searchUserProfileByName
    @Test
    void testSearchUserProfileByName_WithQuery() {
        String searchQuery = "John";
        List<UserProfile> userProfiles = Arrays.asList(user1);
        when(userProfileRepository.findByNameContainingIgnoreCaseAndDeletedAtIsNull(searchQuery))
                .thenReturn(userProfiles);

        List<ReadUserProfileDto> result = service.searchUserProfileByName(searchQuery);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(userProfileRepository, times(1))
                .findByNameContainingIgnoreCaseAndDeletedAtIsNull(searchQuery);
    }

    @Test
    void testSearchUserProfileByName_EmptyQuery() {
        List<UserProfile> allUsers = Arrays.asList(user1, user2, user3);
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(allUsers);

        List<ReadUserProfileDto> result = service.searchUserProfileByName("");

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCaseAndDeletedAtIsNull(anyString());
    }

    @Test
    void testSearchUserProfileByName_NullQuery() {
        List<UserProfile> allUsers = Arrays.asList(user1, user2, user3);
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(allUsers);

        List<ReadUserProfileDto> result = service.searchUserProfileByName(null);

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCaseAndDeletedAtIsNull(anyString());
    }

    @Test
    void testSearchUserProfileByName_WhitespaceQuery() {
        List<UserProfile> allUsers = Arrays.asList(user1, user2, user3);
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(allUsers);

        List<ReadUserProfileDto> result = service.searchUserProfileByName("   ");

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCaseAndDeletedAtIsNull(anyString());
    }

    @Test
    void testSearchUserProfileByName_NoResults() {
        String searchQuery = "NonExistent";
        when(userProfileRepository.findByNameContainingIgnoreCaseAndDeletedAtIsNull(searchQuery))
                .thenReturn(Collections.emptyList());

        List<ReadUserProfileDto> result = service.searchUserProfileByName(searchQuery);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userProfileRepository, times(1))
                .findByNameContainingIgnoreCaseAndDeletedAtIsNull(searchQuery);
    }

    // Test countUserProfileByName
    @Test
    void testCountUserProfileByName_WithQuery() {
        String searchQuery = "John";
        when(userProfileRepository.countByNameContainingIgnoreCaseAndDeletedAtIsNull(searchQuery))
                .thenReturn(1L);

        Long result = service.countUserProfileByName(searchQuery);

        assertNotNull(result);
        assertEquals(1L, result);
        verify(userProfileRepository, times(1))
                .countByNameContainingIgnoreCaseAndDeletedAtIsNull(searchQuery);
    }

    @Test
    void testCountUserProfileByName_EmptyQuery() {
        List<UserProfile> allUsers = Arrays.asList(user1, user2, user3);
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(allUsers);

        Long result = service.countUserProfileByName("");

        assertNotNull(result);
        assertEquals(3L, result);
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
        verify(userProfileRepository, never()).countByNameContainingIgnoreCaseAndDeletedAtIsNull(anyString());
    }

    @Test
    void testCountUserProfileByName_NullQuery() {
        List<UserProfile> allUsers = Arrays.asList(user1, user2, user3);
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(allUsers);

        Long result = service.countUserProfileByName(null);

        assertNotNull(result);
        assertEquals(3L, result);
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
        verify(userProfileRepository, never()).countByNameContainingIgnoreCaseAndDeletedAtIsNull(anyString());
    }

    @Test
    void testCountUserProfileByName_WhitespaceQuery() {
        List<UserProfile> allUsers = Arrays.asList(user1, user2, user3);
        when(userProfileRepository.findByDeletedAtIsNull()).thenReturn(allUsers);

        Long result = service.countUserProfileByName("   ");

        assertNotNull(result);
        assertEquals(3L, result);
        verify(userProfileRepository, times(1)).findByDeletedAtIsNull();
        verify(userProfileRepository, never()).countByNameContainingIgnoreCaseAndDeletedAtIsNull(anyString());
    }
}