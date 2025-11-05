package io.namiraaulia.sidating_app_be.restcontroller;

import io.namiraaulia.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.namiraaulia.sidating_app_be.restservice.PostRestService;
import jakarta.persistence.EntityNotFoundException;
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
class PostRestControllerTest {

    @Mock
    private PostRestService postRestService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PostRestController postRestController;

    private PostResponseDTO mockPost;
    private CreatePostRequestDTO createPostRequestDTO;
    private UpdatePostRequestDTO updatePostRequestDTO;
    private DeletePostRequestDTO deletePostRequestDTO;
    private LikePostRequestDTO likePostRequestDTO;
    private UUID testPostId;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        testPostId = UUID.randomUUID();
        testUserId = UUID.randomUUID();
        
        mockPost = new PostResponseDTO();
        mockPost.setId(testPostId);
        mockPost.setCaption("Test Caption");
        mockPost.setImageUrl("https://example.com/image.jpg");
        mockPost.setLikeCount(0);
        
        createPostRequestDTO = new CreatePostRequestDTO();
        // createPostRequestDTO.setUserProfileId(testUserId);
        createPostRequestDTO.setCaption("New Post");
        createPostRequestDTO.setImageUrl("https://example.com/new.jpg");
        
        updatePostRequestDTO = new UpdatePostRequestDTO();
        updatePostRequestDTO.setId(testPostId);
        updatePostRequestDTO.setCaption("Updated Caption");
        updatePostRequestDTO.setImageUrl("https://example.com/updated.jpg");
        
        deletePostRequestDTO = new DeletePostRequestDTO();
        deletePostRequestDTO.setId(testPostId);
        
        likePostRequestDTO = new LikePostRequestDTO();
        likePostRequestDTO.setId(testPostId);
        // likePostRequestDTO.setUserProfileId(testUserId);
    }

    // ========== GET ALL POSTS TESTS ==========
    
    @Test
    void getAllPost_NoParams_ShouldReturnAllPosts() {
        List<PostResponseDTO> mockList = new ArrayList<>();
        mockList.add(mockPost);
        when(postRestService.getAllPosts()).thenReturn(mockList);

        var response = postRestController.getAllPost(null, null);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Posts retrieved successfully", response.getBody().getMessage());
        assertEquals(mockList, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(postRestService, times(1)).getAllPosts();
        verify(postRestService, never()).getPostByUserId(any());
        verify(postRestService, never()).getPostByDate(any());
        verify(postRestService, never()).getPostByUserIdAndDate(any(), any());
    }

    @Test
    void getAllPost_WithUserIdOnly_ShouldReturnUserPosts() {
        List<PostResponseDTO> mockList = new ArrayList<>();
        mockList.add(mockPost);
        when(postRestService.getPostByUserId(testUserId)).thenReturn(mockList);

        var response = postRestController.getAllPost(testUserId, null);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockList, response.getBody().getData());
        
        verify(postRestService, times(1)).getPostByUserId(testUserId);
        verify(postRestService, never()).getAllPosts();
        verify(postRestService, never()).getPostByDate(any());
        verify(postRestService, never()).getPostByUserIdAndDate(any(), any());
    }

    @Test
    void getAllPost_WithDateOnly_ShouldReturnPostsByDate() {
        String testDate = "2024-01-01";
        List<PostResponseDTO> mockList = new ArrayList<>();
        mockList.add(mockPost);
        when(postRestService.getPostByDate(testDate)).thenReturn(mockList);

        var response = postRestController.getAllPost(null, testDate);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockList, response.getBody().getData());
        
        verify(postRestService, times(1)).getPostByDate(testDate);
        verify(postRestService, never()).getAllPosts();
        verify(postRestService, never()).getPostByUserId(any());
        verify(postRestService, never()).getPostByUserIdAndDate(any(), any());
    }

    @Test
    void getAllPost_WithUserIdAndDate_ShouldReturnFilteredPosts() {
        String testDate = "2024-01-01";
        List<PostResponseDTO> mockList = new ArrayList<>();
        mockList.add(mockPost);
        when(postRestService.getPostByUserIdAndDate(testUserId, testDate)).thenReturn(mockList);

        var response = postRestController.getAllPost(testUserId, testDate);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockList, response.getBody().getData());
        
        verify(postRestService, times(1)).getPostByUserIdAndDate(testUserId, testDate);
        verify(postRestService, never()).getAllPosts();
        verify(postRestService, never()).getPostByUserId(any());
        verify(postRestService, never()).getPostByDate(any());
    }

    @Test
    void getAllPost_EmptyResult_ShouldReturnEmptyList() {
        List<PostResponseDTO> emptyList = new ArrayList<>();
        when(postRestService.getAllPosts()).thenReturn(emptyList);

        var response = postRestController.getAllPost(null, null);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getData().isEmpty());
    }

    // ========== GET POST DETAIL TESTS ==========
    
    @Test
    void getPostDetail_WithValidId_ShouldReturnPost() {
        when(postRestService.getPostById(testPostId)).thenReturn(mockPost);

        var response = postRestController.getPostDetail(testPostId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Post Retreived Successfully", response.getBody().getMessage());
        assertEquals(mockPost, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(postRestService, times(1)).getPostById(testPostId);
    }

    @Test
    void getPostDetail_WithInvalidId_ShouldReturnNotFound() {
        UUID invalidId = UUID.randomUUID();
        when(postRestService.getPostById(invalidId)).thenReturn(null);

        var response = postRestController.getPostDetail(invalidId);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("Post not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(postRestService, times(1)).getPostById(invalidId);
    }

    // ========== CREATE POST TESTS ==========
    
    @Test
    void createPost_WithValidData_ShouldReturnCreated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.createPost(any(CreatePostRequestDTO.class))).thenReturn(mockPost);

        var response = postRestController.createPost(createPostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertEquals("Post created sucesfully", response.getBody().getMessage());
        assertEquals(mockPost, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(postRestService, times(1)).createPost(createPostRequestDTO);
    }

    @Test
    void createPost_WithValidationErrors_ShouldReturnBadRequest() {
        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("createPostRequestDTO", "caption", "Caption is required"));
        fieldErrors.add(new FieldError("createPostRequestDTO", "imageUrl", "Image URL is required"));
        
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        var response = postRestController.createPost(createPostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Caption is required"));
        assertTrue(response.getBody().getMessage().contains("Image URL is required"));
        assertNull(response.getBody().getData());
        
        verify(postRestService, never()).createPost(any());
    }

    @Test
    void createPost_UserNotFound_ShouldReturnNotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.createPost(any(CreatePostRequestDTO.class))).thenReturn(null);

        var response = postRestController.createPost(createPostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("Failed to create post: User Not Found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    // ========== UPDATE POST TESTS ==========
    
    @Test
    void updatePost_WithValidData_ShouldReturnUpdated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.updatePost(any(UpdatePostRequestDTO.class))).thenReturn(mockPost);

        var response = postRestController.updatePost(updatePostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Post updated successfully.", response.getBody().getMessage());
        assertEquals(mockPost, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(postRestService, times(1)).updatePost(updatePostRequestDTO);
    }

    @Test
    void updatePost_WithValidationErrors_ShouldReturnBadRequest() {
        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("updatePostRequestDTO", "id", "ID is required"));
        
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        var response = postRestController.updatePost(updatePostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("ID is required"));
        assertNull(response.getBody().getData());
        
        verify(postRestService, never()).updatePost(any());
    }

    @Test
    void updatePost_PostNotFound_ShouldReturnNotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.updatePost(any(UpdatePostRequestDTO.class))).thenReturn(null);

        var response = postRestController.updatePost(updatePostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("Failed to update post: Post with the given ID was not found.", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    // ========== DELETE POST TESTS ==========
    
    // @Test
    // void deletePost_WithValidId_ShouldReturnSuccess() {
    //     when(bindingResult.hasFieldErrors()).thenReturn(false);
    //     doNothing().when(postRestService).deletePost(any(DeletePostRequestDTO.class));

    //     var response = postRestController.deletePost(deletePostRequestDTO, bindingResult);

    //     assertNotNull(response);
    //     assertEquals(HttpStatus.OK, response.getStatusCode());
    //     assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
    //     assertEquals("Post deleted successfully (soft delete).", response.getBody().getMessage());
    //     assertNull(response.getBody().getData());
    //     assertNotNull(response.getBody().getTimestamp());
        
    //     verify(postRestService, times(1)).deletePost(deletePostRequestDTO);
    // }

    // @Test
    // void deletePost_WithValidationErrors_ShouldReturnBadRequest() {
    //     List<FieldError> fieldErrors = new ArrayList<>();
    //     fieldErrors.add(new FieldError("deletePostRequestDTO", "id", "ID is required"));
        
    //     when(bindingResult.hasFieldErrors()).thenReturn(true);
    //     when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

    //     var response = postRestController.deletePost(deletePostRequestDTO, bindingResult);

    //     assertNotNull(response);
    //     assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    //     assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
    //     assertTrue(response.getBody().getMessage().contains("ID is required"));
    //     assertNull(response.getBody().getData());
        
    //     verify(postRestService, never()).deletePost(any());
    // }

    // @Test
    // void deletePost_PostNotFound_ShouldReturnNotFound() {
    //     when(bindingResult.hasFieldErrors()).thenReturn(false);
    //     doThrow(new RuntimeException("Post not found"))
    //             .when(postRestService).deletePost(any(DeletePostRequestDTO.class));

    //     var response = postRestController.deletePost(deletePostRequestDTO, bindingResult);

    //     assertNotNull(response);
    //     assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    //     assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
    //     assertEquals("Post not found", response.getBody().getMessage());
    //     assertNull(response.getBody().getData());
    // }

    // ========== LIKE POST TESTS ==========
    
    @Test
    void likePost_WithValidData_ShouldReturnSuccess() {
        PostResponseDTO likedPost = new PostResponseDTO();
        likedPost.setId(testPostId);
        likedPost.setLikeCount(1);
        
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.likePost(any(LikePostRequestDTO.class))).thenReturn(likedPost);

        var response = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Post liked/unliked successfully.", response.getBody().getMessage());
        assertEquals(likedPost, response.getBody().getData());
        assertEquals(1, response.getBody().getData().getLikeCount());
        assertNotNull(response.getBody().getTimestamp());
        
        verify(postRestService, times(1)).likePost(likePostRequestDTO);
    }

    @Test
    void likePost_WithValidationErrors_ShouldReturnBadRequest() {
        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("likePostRequestDTO", "postId", "Post ID is required"));
        fieldErrors.add(new FieldError("likePostRequestDTO", "userProfileId", "User Profile ID is required"));
        
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        var response = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Post ID is required"));
        assertTrue(response.getBody().getMessage().contains("User Profile ID is required"));
        assertNull(response.getBody().getData());
        
        verify(postRestService, never()).likePost(any());
    }

    @Test
    void likePost_PostNotFound_ShouldReturnNotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.likePost(any(LikePostRequestDTO.class)))
                .thenThrow(new EntityNotFoundException("Post not found"));

        var response = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("Post not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void likePost_ServiceThrowsException_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.likePost(any(LikePostRequestDTO.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        var response = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("Failed to process like post request.", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void likePost_UnlikeScenario_ShouldDecreaseLikeCount() {
        PostResponseDTO unlikedPost = new PostResponseDTO();
        unlikedPost.setId(testPostId);
        unlikedPost.setLikeCount(0);
        
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(postRestService.likePost(any(LikePostRequestDTO.class))).thenReturn(unlikedPost);

        var response = postRestController.likePost(likePostRequestDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().getData().getLikeCount());
    }
}