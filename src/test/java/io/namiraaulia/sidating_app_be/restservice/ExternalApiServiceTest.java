package io.namiraaulia.sidating_app_be.restservice;

import io.namiraaulia.sidating_app_be.restdto.external.BaseResponseDTO;
import io.namiraaulia.sidating_app_be.restdto.external.PostDTO;
import io.namiraaulia.sidating_app_be.restdto.external.UserProfileDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SuppressWarnings("unchecked")
class ExternalApiServiceTest {

    private ExternalApiService externalApiService;
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        externalApiService = new ExternalApiService();
        restTemplate = mock(RestTemplate.class);
        ReflectionTestUtils.setField(externalApiService, "restTemplate", restTemplate);
        ReflectionTestUtils.setField(externalApiService, "be1Url", "http://localhost:8081");
    }

    @Test
    void testCreateHeaders_withAuthHeader() {
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer token123");

        ServletRequestAttributes attributes = new ServletRequestAttributes(mockRequest);
        try (MockedStatic<RequestContextHolder> mocked = mockStatic(RequestContextHolder.class)) {
            mocked.when(RequestContextHolder::getRequestAttributes).thenReturn(attributes);
            HttpHeaders headers = (HttpHeaders) ReflectionTestUtils.invokeMethod(externalApiService, "createHeaders");
            assertEquals("Bearer token123", headers.getFirst("Authorization"));
        }
    }

    @Test
    void testCreateHeaders_noAuthHeader() {
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getHeader("Authorization")).thenReturn(null);
        ServletRequestAttributes attributes = new ServletRequestAttributes(mockRequest);
        try (MockedStatic<RequestContextHolder> mocked = mockStatic(RequestContextHolder.class)) {
            mocked.when(RequestContextHolder::getRequestAttributes).thenReturn(attributes);
            HttpHeaders headers = (HttpHeaders) ReflectionTestUtils.invokeMethod(externalApiService, "createHeaders");
            assertNull(headers.getFirst("Authorization"));
        }
    }

    @Test
    void testGetUserProfile_success() {
        UUID userId = UUID.randomUUID();
        UserProfileDTO dto = new UserProfileDTO();
        dto.setUsername("namira");

        BaseResponseDTO<UserProfileDTO> body = new BaseResponseDTO<>();
        body.setData(dto);

        ResponseEntity<BaseResponseDTO<UserProfileDTO>> response = ResponseEntity.ok(body);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class))
        ).thenReturn(response);

        UserProfileDTO result = externalApiService.getUserProfile(userId);
        assertNotNull(result);
        assertEquals("namira", result.getUsername());
    }

    @Test
    void testGetUserProfile_nullResponse() {
        UUID userId = UUID.randomUUID();
        ResponseEntity<BaseResponseDTO<UserProfileDTO>> response = ResponseEntity.ok(null);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(response);
        assertNull(externalApiService.getUserProfile(userId));
    }

    @Test
    void testGetUserProfile_exception() {
        UUID userId = UUID.randomUUID();
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Server down"));
        assertNull(externalApiService.getUserProfile(userId));
    }

    @Test
    void testGetPost_success() {
        UUID postId = UUID.randomUUID();
        PostDTO dto = new PostDTO();
        dto.setCaption("Test Post");

        BaseResponseDTO<PostDTO> body = new BaseResponseDTO<>();
        body.setData(dto);
        ResponseEntity<BaseResponseDTO<PostDTO>> response = ResponseEntity.ok(body);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(response);

        PostDTO result = externalApiService.getPost(postId);
        assertNotNull(result);
        assertEquals("Test Post", result.getCaption());
    }

    @Test
    void testGetPost_exception() {
        UUID postId = UUID.randomUUID();
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("API down"));
        assertNull(externalApiService.getPost(postId));
    }

    @Test
    void testGetUserProfileByUsername_success() {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setUsername("namira");
        List<UserProfileDTO> list = Collections.singletonList(dto);

        ExternalApiService spyService = spy(externalApiService);
        doReturn(list).when(spyService).searchUserProfilesByName("namira");

        UserProfileDTO result = spyService.getUserProfileByUsername("namira");
        assertNotNull(result);
        assertEquals("namira", result.getUsername());
    }

    @Test
    void testGetUserProfileByUsername_emptyList() {
        ExternalApiService spyService = spy(externalApiService);
        doReturn(Collections.emptyList()).when(spyService).searchUserProfilesByName("notfound");

        UserProfileDTO result = spyService.getUserProfileByUsername("notfound");
        assertNull(result);
    }

    @Test
    void testGetUserProfileByUsername_exception() {
        ExternalApiService spyService = spy(externalApiService);
        doThrow(new RuntimeException("API error")).when(spyService).searchUserProfilesByName("error");
        assertNull(spyService.getUserProfileByUsername("error"));
    }

    @Test
    void testSearchUserProfilesByName_success() {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setUsername("namira");
        List<UserProfileDTO> list = Collections.singletonList(dto);

        BaseResponseDTO<List<UserProfileDTO>> body = new BaseResponseDTO<>();
        body.setData(list);
        ResponseEntity<BaseResponseDTO<List<UserProfileDTO>>> response = ResponseEntity.ok(body);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(response);

        List<UserProfileDTO> result = externalApiService.searchUserProfilesByName("namira");
        assertEquals(1, result.size());
    }

    @Test
    void testSearchUserProfilesByName_exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Timeout"));
        List<UserProfileDTO> result = externalApiService.searchUserProfilesByName("error");
        assertTrue(result.isEmpty());
    }
}
