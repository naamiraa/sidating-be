// package io.namiraaulia.sidating_app_be.controller;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.test.web.servlet.MockMvc;

// import io.namiraaulia.sidating_app_be.dto.user.CreateUserDto;
// import io.namiraaulia.sidating_app_be.dto.user.ReadUserProfileDto;
// import io.namiraaulia.sidating_app_be.dto.user.UpdateUserDto;
// import io.namiraaulia.sidating_app_be.model.UserProfile;
// import io.namiraaulia.sidating_app_be.service.UserProfileService;

// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.Arrays;
// import java.util.Collections;
// import java.util.List;
// import java.util.UUID;

// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.when;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @Disabled
// @SpringBootTest
// @AutoConfigureMockMvc
// public class UserProfileControllerTest {
    
//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private UserProfileService userProfileService;

//     private UUID existingId;
//     private UUID fakeId;
//     private UserProfile dummyProfile1;
//     private UserProfile dummyProfile2;
//     private ReadUserProfileDto readDto1;
//     private ReadUserProfileDto readDto2;

//     @BeforeEach
//     void setup() {
//         existingId = UUID.randomUUID();
//         fakeId = UUID.randomUUID();

//         // UserProfile objects
//         dummyProfile1 = UserProfile.builder()
//                 .id(existingId)
//                 .name("Test User")
//                 .nickname("Tester")
//                 .email("test@example.com")
//                 .phoneNumber("0811223344")
//                 .birthdate(LocalDate.of(1995, 1, 1))
//                 .gender("MALE")
//                 .location("Jakarta")
//                 .bio("Hello I am a test user")
//                 .hobbies("Gaming, Reading")
//                 .interests("Technology, Music")
//                 .isActive(true)
//                 .createdAt(LocalDateTime.now().minusDays(5))
//                 .updatedAt(LocalDateTime.now().minusDays(1))
//                 .build();

//         dummyProfile2 = UserProfile.builder()
//                 .id(UUID.randomUUID())
//                 .name("Jane Doe")
//                 .nickname("Jane")
//                 .email("jane@example.com")
//                 .phoneNumber("0822334455")
//                 .birthdate(LocalDate.of(1990, 5, 15))
//                 .gender("FEMALE")
//                 .location("Bandung")
//                 .bio("Hello I am Jane")
//                 .hobbies("Cooking, Traveling")
//                 .interests("Food, Culture")
//                 .isActive(true)
//                 .createdAt(LocalDateTime.now().minusDays(10))
//                 .updatedAt(LocalDateTime.now().minusDays(2))
//                 .build();

//         // ReadUserProfileDto objects
//         readDto1 = ReadUserProfileDto.builder()
//                 .id(existingId)
//                 .name("Test User")
//                 .nickname("Tester")
//                 .email("test@example.com")
//                 .phoneNumber("0811223344")
//                 .birthdate(LocalDate.of(1995, 1, 1))
//                 .age(29)
//                 .ageGroup("26-35")
//                 .gender("MALE")
//                 .location("Jakarta")
//                 .bio("Hello I am a test user")
//                 .hobbies("Gaming, Reading")
//                 .interests("Technology, Music")
//                 .createdAt(LocalDateTime.now().minusDays(5))
//                 .updatedAt(LocalDateTime.now().minusDays(1))
//                 .build();

//         readDto2 = ReadUserProfileDto.builder()
//                 .id(dummyProfile2.getId())
//                 .name("Jane Doe")
//                 .nickname("Jane")
//                 .email("jane@example.com")
//                 .phoneNumber("0822334455")
//                 .birthdate(LocalDate.of(1990, 5, 15))
//                 .age(34)
//                 .ageGroup("26-35")
//                 .gender("FEMALE")
//                 .location("Bandung")
//                 .bio("Hello I am Jane")
//                 .hobbies("Cooking, Traveling")
//                 .interests("Food, Culture")
//                 .createdAt(LocalDateTime.now().minusDays(10))
//                 .updatedAt(LocalDateTime.now().minusDays(2))
//                 .build();

//         // Default mocking
//         when(userProfileService.getAllUserProfileDto()).thenReturn(Arrays.asList(readDto1, readDto2));
//         when(userProfileService.getUserProfile(existingId)).thenReturn(dummyProfile1);
//         when(userProfileService.getUserProfile(fakeId)).thenReturn(null);
//         when(userProfileService.createUserProfile(any(CreateUserDto.class))).thenReturn(dummyProfile1);
//         when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(dummyProfile1);
//         when(userProfileService.deleteProfile(existingId)).thenReturn(dummyProfile1);
//         when(userProfileService.deleteProfile(fakeId)).thenReturn(null);
//         when(userProfileService.getAllUserProfile()).thenReturn(Arrays.asList(dummyProfile1, dummyProfile2));
//     }

//     // Test getAllProfile - Default (no search)
//     @Test
//     void testGetAllProfiles_NoSearch() throws Exception {
//         mockMvc.perform(get("/profile"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/view-all"))
//                 .andExpect(model().attributeExists("userProfiles"))
//                 .andExpect(model().attribute("isSearchResult", false))
//                 .andExpect(model().attribute("totalCount", 2L))
//                 .andExpect(model().attributeDoesNotExist("searchQuery"))
//                 .andExpect(model().attributeDoesNotExist("searchResultCount"));
//     }

//     // Test getAllProfile - With search query
//     @Test
//     void testGetAllProfiles_WithSearch() throws Exception {
//         String searchQuery = "Test";
//         List<ReadUserProfileDto> searchResults = Arrays.asList(readDto1);
        
//         when(userProfileService.searchUserProfileByName(searchQuery)).thenReturn(searchResults);
//         when(userProfileService.countUserProfileByName(searchQuery)).thenReturn(1L);

//         mockMvc.perform(get("/profile").param("search", searchQuery))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/view-all"))
//                 .andExpect(model().attributeExists("userProfiles"))
//                 .andExpect(model().attribute("isSearchResult", true))
//                 .andExpect(model().attribute("searchQuery", searchQuery))
//                 .andExpect(model().attribute("searchResultCount", 1L))
//                 .andExpect(model().attribute("totalCount", 1L));
//     }

//     // Test getAllProfile - With empty search query
//     @Test
//     void testGetAllProfiles_WithEmptySearch() throws Exception {
//         mockMvc.perform(get("/profile").param("search", ""))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/view-all"))
//                 .andExpect(model().attribute("isSearchResult", false))
//                 .andExpect(model().attribute("totalCount", 2L));
//     }

//     // Test getAllProfile - With whitespace search query
//     @Test
//     void testGetAllProfiles_WithWhitespaceSearch() throws Exception {
//         mockMvc.perform(get("/profile").param("search", "   "))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/view-all"))
//                 .andExpect(model().attribute("isSearchResult", false))
//                 .andExpect(model().attribute("totalCount", 2L));
//     }

//     // Test getAllProfile - Search with no results
//     @Test
//     void testGetAllProfiles_SearchNoResults() throws Exception {
//         String searchQuery = "NonExistent";
//         when(userProfileService.searchUserProfileByName(searchQuery)).thenReturn(Collections.emptyList());
//         when(userProfileService.countUserProfileByName(searchQuery)).thenReturn(0L);

//         mockMvc.perform(get("/profile").param("search", searchQuery))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/view-all"))
//                 .andExpect(model().attribute("isSearchResult", true))
//                 .andExpect(model().attribute("searchQuery", searchQuery))
//                 .andExpect(model().attribute("searchResultCount", 0L))
//                 .andExpect(model().attribute("totalCount", 0L));
//     }

//     // Test getProfileById - Success
//     @Test
//     void testGetProfileByIdFound() throws Exception {
//         mockMvc.perform(get("/profile/" + existingId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/detail"))
//                 .andExpect(model().attributeExists("userProfile"))
//                 .andExpect(model().attribute("userProfile", dummyProfile1));
//     }

//     // Test getProfileById - Not Found
//     @Test
//     void testGetProfileByIdNotFound() throws Exception {
//         mockMvc.perform(get("/profile/" + fakeId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attributeExists("title"))
//                 .andExpect(model().attributeExists("message"))
//                 .andExpect(model().attribute("title", "Profile Not Found"));
//     }

//     // Test formProfile (create form)
//     @Test
//     void testFormProfile_Create() throws Exception {
//         mockMvc.perform(get("/profile/create"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/form"))
//                 .andExpect(model().attribute("isEdit", false))
//                 .andExpect(model().attributeExists("userProfile"));
//     }

//     // Test createProfile - Success
//     @Test
//     void testCreateProfile_Success() throws Exception {
//         mockMvc.perform(post("/profile/create")
//                 .param("name", "Test User")
//                 .param("nickname", "Tester")
//                 .param("email", "test@example.com")
//                 .param("phoneNumber", "0811223344")
//                 .param("birthdate", "2000-01-01")
//                 .param("bio", "Hello I am bio")
//                 .param("gender", "MALE")
//                 .param("location", "Jakarta")
//                 .param("hobbies", "Gaming")
//                 .param("interests", "Coding")
//                 .param("active", "true"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/profile"))
//                 .andExpect(flash().attributeExists("successMessage"));
//     }

//     // Test createProfile - Validation Error
//     @Test
//     void testCreateProfile_ValidationError() throws Exception {
//         mockMvc.perform(post("/profile/create")
//                 .param("name", "") 
//                 .param("email", "invalid-email")) 
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/form"))
//                 .andExpect(model().attribute("isEdit", false));
//     }

//     // Test createProfile - Missing required fields
//     @Test
//     void testCreateProfile_MissingRequiredFields() throws Exception {
//         mockMvc.perform(post("/profile/create"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/form"))
//                 .andExpect(model().attribute("isEdit", false));
//     }

//     // Test formEditProfile - Found
//     @Test
//     void testFormEditProfile_Found() throws Exception {
//         mockMvc.perform(get("/profile/update/" + existingId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/form"))
//                 .andExpect(model().attribute("isEdit", true))
//                 .andExpect(model().attributeExists("userProfile"))
//                 .andExpect(model().attribute("profileId", existingId));
//     }

//     // Test formEditProfile - Not Found
//     @Test
//     void testFormEditProfile_NotFound() throws Exception {
//         mockMvc.perform(get("/profile/update/" + fakeId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attributeExists("title"))
//                 .andExpect(model().attributeExists("message"))
//                 .andExpect(model().attribute("title", "Profile Not Found"));
//     }

//     // Test updateProfile - Success
//     @Test
//     void testUpdateProfile_Success() throws Exception {
//         mockMvc.perform(put("/profile/update/" + existingId)
//                 .param("id", existingId.toString())
//                 .param("name", "Updated User")
//                 .param("nickname", "UpdatedNick")
//                 .param("email", "update@example.com")
//                 .param("phoneNumber", "0818764565")
//                 .param("birthdate", "1999-12-31")
//                 .param("bio", "Updated bio")
//                 .param("gender", "FEMALE")
//                 .param("location", "Bandung")
//                 .param("hobbies", "Traveling")
//                 .param("interests", "Coding")
//                 .param("active", "true"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/profile"))
//                 .andExpect(flash().attributeExists("successMessage"));
//     }

//     // Test updateProfile - Validation Error
//     @Test
//     void testUpdateProfile_ValidationError() throws Exception {
//         mockMvc.perform(put("/profile/update/" + existingId)
//                 .param("id", existingId.toString())
//                 .param("name", "") 
//                 .param("email", "invalid")) 
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/form"))
//                 .andExpect(model().attribute("isEdit", true))
//                 .andExpect(model().attribute("profileId", existingId));
//     }

//     // Test updateProfile - User Not Found
//     @Test
//     void testUpdateProfile_UserNotFound() throws Exception {
//         when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(null);

//         mockMvc.perform(put("/profile/update/" + fakeId)
//                 .param("id", fakeId.toString())
//                 .param("name", "Not Exist")
//                 .param("nickname", "None")
//                 .param("email", "none@example.com")
//                 .param("phoneNumber", "0800000")
//                 .param("birthdate", "1990-01-01")
//                 .param("bio", "No bio")
//                 .param("gender", "MALE")
//                 .param("location", "Nowhere")
//                 .param("hobbies", "None")
//                 .param("interests", "None")
//                 .param("active", "false"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/profile"))
//                 .andExpect(flash().attributeExists("errorMessage"));
//     }

//     // Test deleteProfile - Success
//     @Test
//     void testDeleteProfile_Success() throws Exception {
//         mockMvc.perform(delete("/profile/delete/" + existingId))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/profile"))
//                 .andExpect(flash().attributeExists("successMessage"));
//     }

//     // Test deleteProfile - Not Found
//     @Test
//     void testDeleteProfile_NotFound() throws Exception {
//         mockMvc.perform(delete("/profile/delete/" + fakeId))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/profile"))
//                 .andExpect(flash().attributeExists("errorMessage"));
//     }

//     // Test matchForm
//     @Test
//     void testMatchForm() throws Exception {
//         mockMvc.perform(get("/profile/match"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/match"))
//                 .andExpect(model().attributeExists("userProfiles"));
//     }

//     // Test calculateMatch - Success
//     @Test
//     void testCalculateMatch_Success() throws Exception {
//         UUID user1Id = existingId;
//         UUID user2Id = dummyProfile2.getId();

//         when(userProfileService.getUserProfile(user1Id)).thenReturn(dummyProfile1);
//         when(userProfileService.getUserProfile(user2Id)).thenReturn(dummyProfile2);
//         when(userProfileService.getRandomMatchScore(user1Id, user2Id)).thenReturn(80);
//         when(userProfileService.getMatchMessage(80)).thenReturn("Cocok");
//         when(userProfileService.getMatchImage(80)).thenReturn("http://example.com/img.jpg");

//         mockMvc.perform(post("/profile/match")
//                 .param("user1Id", user1Id.toString())
//                 .param("user2Id", user2Id.toString()))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/match"))
//                 .andExpect(model().attributeExists("userProfiles"))
//                 .andExpect(model().attributeExists("user1"))
//                 .andExpect(model().attributeExists("user2"))
//                 .andExpect(model().attribute("score", 80))
//                 .andExpect(model().attribute("message", "Cocok"))
//                 .andExpect(model().attribute("imageUrl", "http://example.com/img.jpg"));
//     }

//     // Test calculateMatch - User1 not found
//     @Test
//     void testCalculateMatch_User1NotFound() throws Exception {
//         UUID user1Id = fakeId;
//         UUID user2Id = dummyProfile2.getId();

//         when(userProfileService.getUserProfile(user1Id)).thenReturn(null);
//         when(userProfileService.getUserProfile(user2Id)).thenReturn(dummyProfile2);

//         mockMvc.perform(post("/profile/match")
//                 .param("user1Id", user1Id.toString())
//                 .param("user2Id", user2Id.toString()))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attributeExists("title"))
//                 .andExpect(model().attributeExists("message"))
//                 .andExpect(model().attribute("title", "Profile Not Found"));
//     }

//     // Test calculateMatch - User2 not found
//     @Test
//     void testCalculateMatch_User2NotFound() throws Exception {
//         UUID user1Id = existingId;
//         UUID user2Id = fakeId;

//         when(userProfileService.getUserProfile(user1Id)).thenReturn(dummyProfile1);
//         when(userProfileService.getUserProfile(user2Id)).thenReturn(null);

//         mockMvc.perform(post("/profile/match")
//                 .param("user1Id", user1Id.toString())
//                 .param("user2Id", user2Id.toString()))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attribute("title", "Profile Not Found"));
//     }

//     // Test calculateMatch - Both users not found
//     @Test
//     void testCalculateMatch_BothUsersNotFound() throws Exception {
//         UUID user1Id = fakeId;
//         UUID user2Id = UUID.randomUUID();

//         when(userProfileService.getUserProfile(user1Id)).thenReturn(null);
//         when(userProfileService.getUserProfile(user2Id)).thenReturn(null);

//         mockMvc.perform(post("/profile/match")
//                 .param("user1Id", user1Id.toString())
//                 .param("user2Id", user2Id.toString()))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attribute("title", "Profile Not Found"));
//     }

//     // Test calculateMatch - Different match scores
//     @Test
//     void testCalculateMatch_DifferentScores() throws Exception {
//         UUID user1Id = existingId;
//         UUID user2Id = dummyProfile2.getId();

//         when(userProfileService.getUserProfile(user1Id)).thenReturn(dummyProfile1);
//         when(userProfileService.getUserProfile(user2Id)).thenReturn(dummyProfile2);

//         // Test with score 30 (Sebatas Teman)
//         when(userProfileService.getRandomMatchScore(user1Id, user2Id)).thenReturn(30);
//         when(userProfileService.getMatchMessage(30)).thenReturn("Sebatas Teman");
//         when(userProfileService.getMatchImage(30)).thenReturn("http://example.com/friends.jpg");

//         mockMvc.perform(post("/profile/match")
//                 .param("user1Id", user1Id.toString())
//                 .param("user2Id", user2Id.toString()))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/match"))
//                 .andExpect(model().attribute("score", 30))
//                 .andExpect(model().attribute("message", "Sebatas Teman"))
//                 .andExpect(model().attribute("imageUrl", "http://example.com/friends.jpg"));
//     }

//     // Test with invalid UUID format
//     @Test
//     void testGetProfileById_InvalidUUID() throws Exception {
//         mockMvc.perform(get("/profile/invalid-uuid"))
//                 .andExpect(status().isBadRequest());
//     }

//     // Test update with invalid UUID format
//     @Test
//     void testUpdateProfile_InvalidUUID() throws Exception {
//         mockMvc.perform(put("/profile/update/invalid-uuid")
//                 .param("name", "Test")
//                 .param("email", "test@example.com"))
//                 .andExpect(status().isBadRequest());
//     }

//     // Test delete with invalid UUID format
//     @Test
//     void testDeleteProfile_InvalidUUID() throws Exception {
//         mockMvc.perform(delete("/profile/delete/invalid-uuid"))
//                 .andExpect(status().isBadRequest());
//     }

//     // Test search with special characters
//     @Test
//     void testGetAllProfiles_SearchWithSpecialCharacters() throws Exception {
//         String specialSearch = "Test@#$%";
//         when(userProfileService.searchUserProfileByName(specialSearch)).thenReturn(Collections.emptyList());
//         when(userProfileService.countUserProfileByName(specialSearch)).thenReturn(0L);

//         mockMvc.perform(get("/profile").param("search", specialSearch))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("profile/view-all"))
//                 .andExpect(model().attribute("isSearchResult", true))
//                 .andExpect(model().attribute("searchQuery", specialSearch))
//                 .andExpect(model().attribute("searchResultCount", 0L));
//     }

//     // Test createProfile with boundary values
//     @Test
//     void testCreateProfile_BoundaryValues() throws Exception {
//         mockMvc.perform(post("/profile/create")
//                 .param("name", "A") 
//                 .param("nickname", "B")
//                 .param("email", "a@b.co") 
//                 .param("phoneNumber", "08123456789")
//                 .param("birthdate", "1900-01-01")
//                 .param("bio", "X")
//                 .param("gender", "MALE")
//                 .param("location", "Y")
//                 .param("hobbies", "Z")
//                 .param("interests", "W")
//                 .param("active", "true"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/profile"));
//     }
// }