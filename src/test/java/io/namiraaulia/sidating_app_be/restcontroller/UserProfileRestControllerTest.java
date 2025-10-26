package io.namiraaulia.sidating_app_be.restcontroller;

import io.namiraaulia.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import io.namiraaulia.sidating_app_be.restservice.UserProfileRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileRestControllerTest {

    @Mock
    private UserProfileRestService userProfileRestService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private UserProfileRestController userProfileRestController;

    private UserProfileResponseDTO mockUserProfile;
    private AddUserProfileRequestDTO addUserProfileRequestDTO;
    private UpdateUserProfileRequestDTO updateUserProfileRequestDTO;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        
        mockUserProfile = new UserProfileResponseDTO();
        mockUserProfile.setId(testId);
        mockUserProfile.setName("Test User");
        mockUserProfile.setBio("Test Bio");
        
        addUserProfileRequestDTO = new AddUserProfileRequestDTO();
        addUserProfileRequestDTO.setName("New User");
        addUserProfileRequestDTO.setBio("New Bio");
        
        updateUserProfileRequestDTO = new UpdateUserProfileRequestDTO();
        updateUserProfileRequestDTO.setId(testId);
        updateUserProfileRequestDTO.setName("Updated User");
        updateUserProfileRequestDTO.setBio("Updated Bio");
    }

    // ========== GET ALL PROFILE TESTS ==========
    
    @Test
    void getAllProfile_WithoutSearch_ShouldReturnAllProfiles() {
        List<UserProfileResponseDTO> mockList = new ArrayList<>();
        mockList.add(mockUserProfile);
        when(userProfileRestService.getAllUserProfile()).thenReturn(mockList);

        var response = userProfileRestController.getAllProfile(null);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Data User Profile Berhasil Ditemukan", response.getBody().getMessage());
        assertEquals(mockList, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(userProfileRestService, times(1)).getAllUserProfile();
        verify(userProfileRestService, never()).searchUserProfilesByName(any());
    }

    @Test
    void getAllProfile_WithSearch_ShouldReturnSearchedProfiles() {
        String searchQuery = "Test";
        List<UserProfileResponseDTO> mockList = new ArrayList<>();
        mockList.add(mockUserProfile);
        when(userProfileRestService.searchUserProfilesByName(searchQuery)).thenReturn(mockList);

        var response = userProfileRestController.getAllProfile(searchQuery);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Data User Profile Berhasil Ditemukan", response.getBody().getMessage());
        assertEquals(mockList, response.getBody().getData());
        
        verify(userProfileRestService, times(1)).searchUserProfilesByName(searchQuery);
        verify(userProfileRestService, never()).getAllUserProfile();
    }

    @Test
    void getAllProfile_WithEmptyResult_ShouldReturnEmptyList() {
        List<UserProfileResponseDTO> emptyList = new ArrayList<>();
        when(userProfileRestService.getAllUserProfile()).thenReturn(emptyList);

        var response = userProfileRestController.getAllProfile(null);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getData().isEmpty());
    }

    // ========== GET USER PROFILE BY ID TESTS ==========
    
    @Test
    void getUserProfile_WithValidId_ShouldReturnProfile() {
        when(userProfileRestService.getUserProfile(testId)).thenReturn(mockUserProfile);

        var response = userProfileRestController.getUserProfile(testId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Data User Profile Berhasil Ditemukan", response.getBody().getMessage());
        assertEquals(mockUserProfile, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(userProfileRestService, times(1)).getUserProfile(testId);
    }

    @Test
    void getUserProfile_WithInvalidId_ShouldReturnNotFound() {
        UUID invalidId = UUID.randomUUID();
        when(userProfileRestService.getUserProfile(invalidId)).thenReturn(null);

        var response = userProfileRestController.getUserProfile(invalidId);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("User Profile Tidak Ditemukan", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(userProfileRestService, times(1)).getUserProfile(invalidId);
    }

    // ========== CREATE USER PROFILE TESTS ==========
    
    @Test
    void createUserProfile_WithValidData_ShouldReturnCreated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(userProfileRestService.createUserProfile(any(AddUserProfileRequestDTO.class)))
                .thenReturn(mockUserProfile);

        var response = userProfileRestController.createUserProfile(addUserProfileRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertEquals("Data User Profile Berhasil Dibuat", response.getBody().getMessage());
        assertEquals(mockUserProfile, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(userProfileRestService, times(1)).createUserProfile(addUserProfileRequestDTO);
    }

    @Test
    void createUserProfile_WithValidationErrors_ShouldReturnBadRequest() {
        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("addUserProfileRequestDTO", "name", "Name is required"));
        fieldErrors.add(new FieldError("addUserProfileRequestDTO", "bio", "Bio is required"));
        
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        var response = userProfileRestController.createUserProfile(addUserProfileRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Name is required"));
        assertTrue(response.getBody().getMessage().contains("Bio is required"));
        assertNull(response.getBody().getData());
        
        verify(userProfileRestService, never()).createUserProfile(any());
    }

    @Test
    void createUserProfile_ServiceReturnsNull_ShouldReturnInternalServerError() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(userProfileRestService.createUserProfile(any(AddUserProfileRequestDTO.class)))
                .thenReturn(null);

        var response = userProfileRestController.createUserProfile(addUserProfileRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertEquals("User Profile Gagal Dibuat", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    // ========== UPDATE USER PROFILE TESTS ==========
    
    @Test
    void updateUserProfile_WithValidData_ShouldReturnUpdated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenReturn(mockUserProfile);

        var response = userProfileRestController.updateUserProfile(updateUserProfileRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Data User Profile Berhasil Diupdate", response.getBody().getMessage());
        assertEquals(mockUserProfile, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(userProfileRestService, times(1)).updateUserProfile(updateUserProfileRequestDTO);
    }

    @Test
    void updateUserProfile_WithValidationErrors_ShouldReturnBadRequest() {
        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("updateUserProfileRequestDTO", "id", "ID is required"));
        
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        var response = userProfileRestController.updateUserProfile(updateUserProfileRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("ID is required"));
        assertNull(response.getBody().getData());
        
        verify(userProfileRestService, never()).updateUserProfile(any());
    }

    @Test
    void updateUserProfile_ProfileNotFound_ShouldReturnNotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenReturn(null);

        
        var response = userProfileRestController.updateUserProfile(updateUserProfileRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("User Profile Tidak Ditemukan", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void updateUserProfile_ServiceThrowsException_ShouldReturnInternalServerError() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        var response = userProfileRestController.updateUserProfile(updateUserProfileRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Terjadi kesalahan pada server"));
        assertTrue(response.getBody().getMessage().contains("Database error"));
        assertNull(response.getBody().getData());
    }

    // ========== DELETE USER PROFILE TESTS ==========
    
    @Test
    void deleteUserProfile_WithValidId_ShouldReturnDeleted() {
        when(userProfileRestService.deleteUserProfile(testId)).thenReturn(mockUserProfile);

        
        var response = userProfileRestController.deleteUserProfile(testId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Data User Profile Berhasil Dihapus", response.getBody().getMessage());
        assertEquals(mockUserProfile, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(userProfileRestService, times(1)).deleteUserProfile(testId);
    }

    @Test
    void deleteUserProfile_ProfileNotFound_ShouldReturnNotFound() {
        UUID invalidId = UUID.randomUUID();
        when(userProfileRestService.deleteUserProfile(invalidId)).thenReturn(null);

        var response = userProfileRestController.deleteUserProfile(invalidId);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("User Profile Tidak Ditemukan", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        
        verify(userProfileRestService, times(1)).deleteUserProfile(invalidId);
    }

    @Test
    void deleteUserProfile_ServiceThrowsException_ShouldReturnInternalServerError() {
        when(userProfileRestService.deleteUserProfile(testId))
                .thenThrow(new RuntimeException("Cannot delete profile"));

        var response = userProfileRestController.deleteUserProfile(testId);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Terjadi kesalahan pada server"));
        assertTrue(response.getBody().getMessage().contains("Cannot delete profile"));
        assertNull(response.getBody().getData());
    }
}