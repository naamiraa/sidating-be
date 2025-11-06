package io.namiraaulia.sidating_app_be.restcontroller;

import io.namiraaulia.sidating_app_be.restdto.request.post.*;
import io.namiraaulia.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.namiraaulia.sidating_app_be.restservice.PostRestService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostRestControllerTest {

    @Mock
    private PostRestService postRestService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PostRestController postRestController;

    private PostResponseDTO postResponseDTO;
    private CreatePostRequestDTO createPostRequestDTO;
    private UpdatePostRequestDTO updatePostRequestDTO;
    private LikePostRequestDTO likePostRequestDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        postResponseDTO = new PostResponseDTO();
        createPostRequestDTO = new CreatePostRequestDTO();
        updatePostRequestDTO = new UpdatePostRequestDTO();
        likePostRequestDTO = new LikePostRequestDTO();
    }

    // ========== getAllPost ==========
    @Test
    void getAllPost_NoFilter_ShouldReturnAllPosts() {
        when(postRestService.getAllPosts()).thenReturn(List.of(postResponseDTO));

        var result = postRestController.getAllPost(null, null);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Posts retrieved successfully", result.getBody().getMessage());
        verify(postRestService).getAllPosts();
    }

    @Test
    void getAllPost_ByUserId_ShouldReturnUserPosts() {
        UUID userId = UUID.randomUUID();
        when(postRestService.getPostByUserId(userId)).thenReturn(List.of(postResponseDTO));

        var result = postRestController.getAllPost(userId, null);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(postRestService).getPostByUserId(userId);
    }

    @Test
    void getAllPost_ByDate_ShouldReturnPostsByDate() {
        when(postRestService.getPostByDate("2025-11-06")).thenReturn(List.of(postResponseDTO));

        var result = postRestController.getAllPost(null, "2025-11-06");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(postRestService).getPostByDate("2025-11-06");
    }

    @Test
    void getAllPost_ByUserIdAndDate_ShouldReturnFilteredPosts() {
        UUID userId = UUID.randomUUID();
        when(postRestService.getPostByUserIdAndDate(userId, "2025-11-06")).thenReturn(List.of(postResponseDTO));

        var result = postRestController.getAllPost(userId, "2025-11-06");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(postRestService).getPostByUserIdAndDate(userId, "2025-11-06");
    }

    // ========== getPostDetail ==========
    @Test
    void getPostDetail_Found_ShouldReturnOk() {
        UUID id = UUID.randomUUID();
        when(postRestService.getPostById(id)).thenReturn(postResponseDTO);

        var result = postRestController.getPostDetail(id);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(postRestService).getPostById(id);
    }

    @Test
    void getPostDetail_NotFound_ShouldReturnNotFound() {
        UUID id = UUID.randomUUID();
        when(postRestService.getPostById(id)).thenReturn(null);

        var result = postRestController.getPostDetail(id);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals("Post not found", result.getBody().getMessage());
    }

    // ========== createPost ==========
    @Test
    void createPost_ValidationError_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("obj", "field", "must not be blank")));

        var result = postRestController.createPost(createPostRequestDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        verify(postRestService, never()).createPost(any());
    }

    @Test
    void createPost_UserNotFound_ShouldReturnNotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.createPost(any())).thenReturn(null);

        var result = postRestController.createPost(createPostRequestDTO, bindingResult);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
    }

    @Test
    void createPost_Success_ShouldReturnCreated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.createPost(any())).thenReturn(postResponseDTO);

        var result = postRestController.createPost(createPostRequestDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        verify(postRestService).createPost(createPostRequestDTO);
    }

    // ========== updatePost ==========
    @Test
    void updatePost_ValidationError_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("obj", "id", "ID required")));

        var result = postRestController.updatePost(updatePostRequestDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    void updatePost_Success_ShouldReturnOk() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.updatePost(any())).thenReturn(postResponseDTO);

        var result = postRestController.updatePost(updatePostRequestDTO, bindingResult);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(postRestService).updatePost(updatePostRequestDTO);
    }

    @Test
    void updatePost_EntityNotFound_ShouldReturnNotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.updatePost(any())).thenThrow(new EntityNotFoundException("Post not found"));

        var result = postRestController.updatePost(updatePostRequestDTO, bindingResult);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals("Post not found", result.getBody().getMessage());
    }

    @Test
    void updatePost_SecurityException_ShouldReturnForbidden() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.updatePost(any())).thenThrow(new SecurityException("Not allowed"));

        var result = postRestController.updatePost(updatePostRequestDTO, bindingResult);

        assertEquals(HttpStatus.FORBIDDEN, result.getStatusCode());
        assertEquals("Not allowed", result.getBody().getMessage());
    }

    // ========== deletePost ==========
    @Test
    void deletePost_Success_ShouldReturnOk() {
        UUID postId = UUID.randomUUID();
        doNothing().when(postRestService).deletePost(postId);

        var result = postRestController.deletePost(postId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(postRestService).deletePost(postId);
    }

    @Test
    void deletePost_EntityNotFound_ShouldReturnNotFound() {
        UUID postId = UUID.randomUUID();
        doThrow(new EntityNotFoundException("Post not found")).when(postRestService).deletePost(postId);

        var result = postRestController.deletePost(postId);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals("Post not found", result.getBody().getMessage());
    }

    @Test
    void deletePost_SecurityException_ShouldReturnForbidden() {
        UUID postId = UUID.randomUUID();
        doThrow(new SecurityException("Access denied")).when(postRestService).deletePost(postId);

        var result = postRestController.deletePost(postId);

        assertEquals(HttpStatus.FORBIDDEN, result.getStatusCode());
        assertEquals("Access denied", result.getBody().getMessage());
    }

    // ========== likePost ==========
    @Test
    void likePost_ValidationError_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("obj", "id", "invalid")));

        var result = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
    }

    @Test
    void likePost_Success_ShouldReturnOk() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.likePost(any())).thenReturn(postResponseDTO);

        var result = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(postRestService).likePost(likePostRequestDTO);
    }

    @Test
    void likePost_EntityNotFound_ShouldReturnNotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.likePost(any())).thenThrow(new EntityNotFoundException("Not found"));

        var result = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
    }

    @Test
    void likePost_GenericException_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.likePost(any())).thenThrow(new RuntimeException("Unknown error"));

        var result = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("Failed to process like post request.", result.getBody().getMessage());
    }

    // ========== random ==========
    @Test
    void random_ShouldReturnOkOrBadRequest() {
        ResponseEntity<?> response = postRestController.random();
        assertTrue(response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.BAD_REQUEST);
    }
}