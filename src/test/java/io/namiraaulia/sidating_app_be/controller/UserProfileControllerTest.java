package io.namiraaulia.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import io.namiraaulia.sidating_app_be.dto.user.CreateUserDto;
import io.namiraaulia.sidating_app_be.dto.user.UpdateUserDto;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.service.UserProfileService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserProfileControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserProfileService userProfileService;

    private UUID existingId;
    private UUID fakeId;
    private UserProfile dummyProfile;

    @BeforeEach
    void setup() {
        CreateUserDto createUserDto = CreateUserDto.builder()
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("8811223344")
                .birthdate(LocalDate.of(2008, 1, 1))
                .build();

        // Dummy data untuk UserProfile
        this.existingId = UUID.randomUUID();
        this.fakeId = UUID.randomUUID();

        this.dummyProfile = UserProfile.builder()
                .id(existingId)
                .name(createUserDto.getName())
                .nickname(createUserDto.getNickname())
                .email(createUserDto.getEmail())
                .phoneNumber(createUserDto.getPhoneNumber())
                .birthdate(createUserDto.getBirthdate())
                .build();

        // Stubbing behavior pakai Mockito
        when(userProfileService.createUserProfile(any(CreateUserDto.class)))
                .thenReturn(dummyProfile);

        List<UserProfile> profiles = List.of(dummyProfile);
        when(userProfileService.getAllUserProfile())
                .thenReturn(profiles);

        when(userProfileService.getUserProfile(existingId))
                .thenReturn(dummyProfile);

        when(userProfileService.getUserProfile(fakeId))
                .thenReturn(null);

        when(userProfileService.updateUserProfile(any(UpdateUserDto.class)))
                .thenReturn(dummyProfile);

        when(userProfileService.deleteProfile(existingId))
                .thenReturn(dummyProfile);

        when(userProfileService.deleteProfile(fakeId))
                .thenReturn(null);
    }



    @Test
    void testGetAllProfiles() throws Exception {
        mockMvc.perform(get("/profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/view-all"))
            .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testGetProfileByIdFound() throws Exception {
        mockMvc.perform(get("/profile/" + existingId))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/detail"))
            .andExpect(model().attributeExists("userProfile"));
    }

    @Test
    void testGetProfileByIdNotFound() throws Exception {
        mockMvc.perform(get("/profile/" + fakeId))
            .andExpect(status().isOk())
            .andExpect(view().name("error/404"))
            .andExpect(model().attributeExists("title"))
            .andExpect(model().attributeExists("message"));
    }

    @Test
    void testFormCreateProfile() throws Exception {
        mockMvc.perform(get("/profile/create"))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/form"))
            .andExpect(model().attribute("isEdit", false))
            .andExpect(model().attributeExists("userProfile"));
    }

    @Test
    void testCreateProfile() throws Exception {
        mockMvc.perform(post("/profile/create")
                        .param("name", "Test User")
                        .param("nickname", "Tester")
                        .param("email", "test@example.com")
                        .param("phoneNumber", "0811223344")
                        .param("birthdate", "2000-01-01"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/profile"));
    }


    @Test
    void testFormEditProfileFound() throws Exception {
        mockMvc.perform(get("/profile/update/" + existingId))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/form"))
            .andExpect(model().attribute("isEdit", true))
            .andExpect(model().attributeExists("userProfile"))
            .andExpect(model().attribute("profileId", existingId));
    }

    @Test
    void testFormEditProfileNotFound() throws Exception {
        mockMvc.perform(get("/profile/update/" + fakeId))
            .andExpect(status().isOk())
            .andExpect(view().name("error/404"))
            .andExpect(model().attributeExists("title"))
            .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdateProfileFound() throws Exception {
        mockMvc.perform(put("/profile/update/" + existingId)                        
                        .param("name", "Updated User")
                        .param("nickname", "UpdatedNick")
                        .param("email", "update@example.com")
                        .param("phoneNumber", "0818764565")
                        .param("birthdate", "1999-12-31"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testUpdateProfileNotFound() throws Exception {
        mockMvc.perform(put("/profile/update/" + fakeId)                        
                        .param("name", "Not Exist")
                        .param("nickname", "None")
                        .param("email", "none@example.com")
                        .param("phoneNumber", "0800000")
                        .param("birthdate", "1990-01-01"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileFound() throws Exception {
        mockMvc.perform(delete("/profile/delete/" + existingId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }
   
    @Test
    void testDeleteProfileNotFound() throws Exception {
        mockMvc.perform(delete("/profile/delete/" + fakeId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testMatchForm() throws Exception {
        mockMvc.perform(get("/profile/match"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testCalculateMatchSuccess() throws Exception {
        UUID user1Id = existingId;
        UUID user2Id = UUID.randomUUID();

        when(userProfileService.getRandomMatchScore(user1Id, user2Id)).thenReturn(80);
        when(userProfileService.getMatchMessage(80)).thenReturn("Cocok");
        when(userProfileService.getMatchImage(80)).thenReturn("http://example.com/img.jpg");


        mockMvc.perform(post("/profile/match")
                        .param("user1Id", user1Id.toString())
                        .param("user2Id", user2Id.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("user1"))
                .andExpect(model().attributeExists("user2"))
                .andExpect(model().attribute("score", 80))
                .andExpect(model().attribute("message", "Cocok"))
                .andExpect(model().attribute("imageUrl", "http://example.com/img.jpg"));
    }

    @Test
    void testCalculateMatchMissingUser() throws Exception {
        UUID randomId1 = UUID.randomUUID();
        UUID randomId2 = UUID.randomUUID();

        when(userProfileService.getUserProfile(randomId1)).thenReturn(null);
        when(userProfileService.getUserProfile(randomId2)).thenReturn(null);

        mockMvc.perform(post("/profile/match")
                        .param("user1Id", randomId1.toString())
                        .param("user2Id", randomId2.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testCalculateMatchUserNotFound() throws Exception {
        UUID notFoundId = UUID.randomUUID();
        when(userProfileService.getUserProfile(notFoundId)).thenReturn(null);

        mockMvc.perform(post("/profile/match")
                        .param("user1Id", notFoundId.toString())
                        .param("user2Id", existingId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

}