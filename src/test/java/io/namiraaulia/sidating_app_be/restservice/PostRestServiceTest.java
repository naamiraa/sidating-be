package io.namiraaulia.sidating_app_be.restservice;

import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.PostRepository;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import io.namiraaulia.sidating_app_be.restdto.request.post.*;
import io.namiraaulia.sidating_app_be.restdto.response.post.PostResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRestServiceImplTest {

    @Mock private PostRepository postRepository;
    @Mock private UserProfileRepository userProfileRepository;
    @InjectMocks private PostRestServiceImpl postRestService;

    private Post mockPost;
    private UserProfile mockUser;
    private UUID testPostId, testUserId;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        testPostId = UUID.randomUUID();
        testUserId = UUID.randomUUID();
        now = LocalDateTime.now();

        mockUser = createUser(testUserId, "Test User", "testuser");
        mockPost = createPost(testPostId, mockUser, "Test Caption", now.minusHours(2), false);
    }

    // Helper methods
    private UserProfile createUser(UUID id, String name, String nickname) {
        UserProfile user = new UserProfile();
        user.setId(id);
        user.setName(name);
        user.setNickname(nickname);
        return user;
    }

    private Post createPost(UUID id, UserProfile user, String caption, LocalDateTime createdAt, boolean deleted) {
        return Post.builder()
                .id(id)
                .userProfileId(user.getId())
                .userProfile(user)
                .imageUrl("https://example.com/image.jpg")
                .caption(caption)
                .createdAt(createdAt)
                .deletedAt(deleted ? now : null)
                .likes(new ArrayList<>())
                .build();
    }

    // ========== GET ALL POSTS ==========
    @Test
    void getAllPosts_ShouldReturnNonDeletedPosts() {
        when(postRepository.findAll()).thenReturn(List.of(mockPost));
        
        List<PostResponseDTO> result = postRestService.getAllPosts();
        
        assertEquals(1, result.size());
        assertEquals(testPostId, result.get(0).getId());
        verify(postRepository).findAll();
    }

    @Test
    void getAllPosts_ShouldFilterDeletedPosts() {
        Post deletedPost = createPost(UUID.randomUUID(), mockUser, "Deleted", now, true);
        when(postRepository.findAll()).thenReturn(List.of(mockPost, deletedPost));
        
        List<PostResponseDTO> result = postRestService.getAllPosts();
        
        assertEquals(1, result.size());
        assertEquals(testPostId, result.get(0).getId());
    }

    @Test
    void getAllPosts_EmptyList_ShouldReturnEmpty() {
        when(postRepository.findAll()).thenReturn(new ArrayList<>());
        assertTrue(postRestService.getAllPosts().isEmpty());
    }

    // ========== GET BY USER ID ==========
    @Test
    void getPostByUserId_ShouldReturnUserPostsAndFilterDeleted() {
        Post deletedPost = createPost(UUID.randomUUID(), mockUser, "Deleted", now, true);
        when(postRepository.findByUserProfileId(testUserId)).thenReturn(List.of(mockPost, deletedPost));
        
        List<PostResponseDTO> result = postRestService.getPostByUserId(testUserId);
        
        assertEquals(1, result.size());
        assertEquals(testPostId, result.get(0).getId());
    }

    // ========== GET BY DATE ==========
    @Test
    void getPostByDate_ShouldReturnPostsByDateAndFilterDeleted() {
        String dateString = "2024-01-15";
        LocalDate date = LocalDate.parse(dateString);
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59, 999_999_999);
        
        Post deletedPost = createPost(UUID.randomUUID(), mockUser, "Deleted", now, true);
        when(postRepository.findByCreatedAtBetween(start, end)).thenReturn(List.of(mockPost, deletedPost));
        
        List<PostResponseDTO> result = postRestService.getPostByDate(dateString);
        
        assertEquals(1, result.size());
        verify(postRepository).findByCreatedAtBetween(start, end);
    }

    // ========== GET BY USER ID AND DATE ==========
    @Test
    void getPostByUserIdAndDate_ShouldReturnFilteredPosts() {
        String dateString = "2024-01-15";
        LocalDate date = LocalDate.parse(dateString);
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59, 999_999_999);
        
        Post deletedPost = createPost(UUID.randomUUID(), mockUser, "Deleted", now, true);
        when(postRepository.findByUserProfileIdAndCreatedAtBetween(testUserId, start, end))
                .thenReturn(List.of(mockPost, deletedPost));
        
        List<PostResponseDTO> result = postRestService.getPostByUserIdAndDate(testUserId, dateString);
        
        assertEquals(1, result.size());
    }

    // ========== GET BY ID ==========
    @Test
    void getPostById_ValidId_ShouldReturnPost() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        assertNotNull(result);
        assertEquals(testPostId, result.getId());
        assertEquals("Test User", result.getUserProfileName());
    }

    @Test
    void getPostById_InvalidId_ShouldReturnNull() {
        when(postRepository.findById(any())).thenReturn(Optional.empty());
        assertNull(postRestService.getPostById(UUID.randomUUID()));
    }

    // // ========== CREATE POST ==========
    // @Test
    // void createPost_ValidData_ShouldCreatePost() {
    //     CreatePostRequestDTO dto = new CreatePostRequestDTO();
    //     dto.setUserProfileId(testUserId);
    //     dto.setCaption("New Post");
    //     dto.setImageUrl("https://example.com/new.jpg");

    //     when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
    //     when(postRepository.save(any(Post.class))).thenReturn(mockPost);
        
    //     PostResponseDTO result = postRestService.createPost(dto);
        
    //     assertNotNull(result);
    //     verify(userProfileRepository).findById(testUserId);
    //     verify(postRepository).save(any(Post.class));
    // }

    // @Test
    // void createPost_UserNotFound_ShouldReturnNull() {
    //     CreatePostRequestDTO dto = new CreatePostRequestDTO();
    //     dto.setUserProfileId(testUserId);
        
    //     when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());
        
    //     assertNull(postRestService.createPost(dto));
    //     verify(postRepository, never()).save(any());
    // }

    // ========== UPDATE POST ==========
    @Test
    void updatePost_ValidData_ShouldUpdate() {
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        dto.setCaption("Updated");
        dto.setImageUrl("https://example.com/updated.jpg");

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(postRepository.save(any())).thenReturn(mockPost);
        
        assertNotNull(postRestService.updatePost(dto));
        verify(postRepository).save(mockPost);
    }

    @Test
    void updatePost_WithUserProfileId_ShouldUpdateUser() {
        UUID newUserId = UUID.randomUUID();
        UserProfile newUser = createUser(newUserId, "New User", "newuser");
        
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        dto.setUserProfileId(newUserId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(userProfileRepository.findById(newUserId)).thenReturn(Optional.of(newUser));
        when(postRepository.save(any())).thenReturn(mockPost);
        
        assertNotNull(postRestService.updatePost(dto));
        verify(userProfileRepository).findById(newUserId);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void updatePost_BlankCaption_ShouldNotUpdate(String caption) {
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        dto.setCaption(caption);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(postRepository.save(any())).thenReturn(mockPost);
        
        assertNotNull(postRestService.updatePost(dto));
    }

    @Test
    void updatePost_PostNotFound_ShouldReturnNull() {
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());
        
        assertNull(postRestService.updatePost(dto));
        verify(postRepository, never()).save(any());
    }

    // ========== DELETE POST ==========
    // @Test
    // void deletePost_ValidId_ShouldSoftDelete() {
    //     DeletePostRequestDTO dto = new DeletePostRequestDTO();
    //     dto.setId(testPostId);

    //     when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
    //     when(postRepository.save(any())).thenReturn(mockPost);
        
    //     postRestService.deletePost(dto);
        
    //     assertNotNull(mockPost.getDeletedAt());
    //     verify(postRepository).save(mockPost);
    // }

    // @Test
    // void deletePost_PostNotFound_ShouldThrowException() {
    //     DeletePostRequestDTO dto = new DeletePostRequestDTO();
    //     dto.setId(testPostId);
        
    //     when(postRepository.findById(testPostId)).thenReturn(Optional.empty());
        
    //     RuntimeException ex = assertThrows(RuntimeException.class, () -> postRestService.deletePost(dto));
    //     assertEquals("Post with the given ID was not found.", ex.getMessage());
    // }

    // // ========== LIKE POST ==========
    // @Test
    // void likePost_NewLike_ShouldAddUser() {
    //     LikePostRequestDTO dto = new LikePostRequestDTO();
    //     dto.setId(testPostId);
    //     dto.setUserProfileId(testUserId);

    //     when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
    //     when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
    //     when(postRepository.save(any())).thenReturn(mockPost);
        
    //     postRestService.likePost(dto);
        
    //     assertEquals(1, mockPost.getLikes().size());
    //     assertTrue(mockPost.getLikes().contains(mockUser));
    // }

    // @Test
    // void likePost_Unlike_ShouldRemoveUser() {
    //     mockPost.getLikes().add(mockUser);
        
    //     LikePostRequestDTO dto = new LikePostRequestDTO();
    //     dto.setId(testPostId);
    //     dto.setUserProfileId(testUserId);

    //     when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
    //     when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(mockUser));
    //     when(postRepository.save(any())).thenReturn(mockPost);
        
    //     postRestService.likePost(dto);
        
    //     assertEquals(0, mockPost.getLikes().size());
    // }

    // @Test
    // void likePost_PostNotFound_ShouldThrowException() {
    //     LikePostRequestDTO dto = new LikePostRequestDTO();
    //     dto.setId(testPostId);
    //     dto.setUserProfileId(testUserId);
        
    //     when(postRepository.findById(testPostId)).thenReturn(Optional.empty());
        
    //     assertThrows(EntityNotFoundException.class, () -> postRestService.likePost(dto));
    // }

    // @Test
    // void likePost_UserNotFound_ShouldThrowException() {
    //     LikePostRequestDTO dto = new LikePostRequestDTO();
    //     dto.setId(testPostId);
    //     dto.setUserProfileId(testUserId);
        
    //     when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
    //     when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());
        
    //     assertThrows(EntityNotFoundException.class, () -> postRestService.likePost(dto));
    // }

    // ========== MAPPING & EDGE CASES ==========
    @Test
    void mapToDTO_NullUserProfile_ShouldReturnUnknownUser() {
        mockPost.setUserProfile(null);
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        assertEquals("Unknown User", postRestService.getPostById(testPostId).getUserProfileName());
    }

    @Test
    void mapToDTO_WithLikes_ShouldReturnLikesInfo() {
        UserProfile user1 = createUser(UUID.randomUUID(), "User1", "user1");
        UserProfile user2 = createUser(UUID.randomUUID(), "User2", "user2");
        mockPost.getLikes().addAll(List.of(user1, user2));
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        assertEquals(2, result.getLikeCount());
        assertTrue(result.getLikes().containsAll(List.of("user1", "user2")));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 5, 25, 170, 5040, 43800, 525600})
    void mapToDTO_TimeAgo_VariousDurations(long hoursAgo) {
        mockPost.setCreatedAt(LocalDateTime.now().minusHours(hoursAgo));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        String timeAgo = postRestService.getPostById(testPostId).getTimeAgo();
        
        if (hoursAgo < 1) assertEquals("Just Now", timeAgo);
        else if (hoursAgo < 24) assertTrue(timeAgo.contains("hour"));
        else if (hoursAgo < 168) assertTrue(timeAgo.contains("day"));
        else if (hoursAgo < 720) assertTrue(timeAgo.contains("week"));
        else if (hoursAgo < 8760) assertTrue(timeAgo.contains("month"));
        else assertTrue(timeAgo.contains("year"));
    }

    @Test
    void mapToDTO_NullCreatedAt_ShouldReturnUnknownTime() {
        mockPost.setCreatedAt(null);
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        assertEquals("Unknown time", postRestService.getPostById(testPostId).getTimeAgo());
    }
}