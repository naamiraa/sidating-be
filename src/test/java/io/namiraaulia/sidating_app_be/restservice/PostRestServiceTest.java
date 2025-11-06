package io.namiraaulia.sidating_app_be.restservice;

import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.model.Role;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.PostRepository;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import io.namiraaulia.sidating_app_be.restdto.request.post.*;
import io.namiraaulia.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.namiraaulia.sidating_app_be.security.jwt.JwtUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRestServiceTest {

    @Mock private PostRepository postRepository;
    @Mock private UserProfileRepository userProfileRepository;
    @Mock private JwtUtils jwtUtils;
    
    @InjectMocks private PostRestServiceImpl postRestService;

    private Post mockPost;
    private UserProfile mockUser;
    private UUID testPostId, testUserId;
    private LocalDateTime now;
    private String mockUsername = "testuser";
    private Role mockUserRole;
    private Role mockAdminRole;
    
    @BeforeEach
    void setUp() {
        testPostId = UUID.randomUUID();
        testUserId = UUID.randomUUID();
        now = LocalDateTime.now();
        
        // Setup roles
        mockUserRole = new Role();
        mockUserRole.setRoleName("User");
        
        mockAdminRole = new Role();
        mockAdminRole.setRoleName("Admin");
        
        // Setup mock user
        mockUser = new UserProfile();
        mockUser.setId(testUserId);
        mockUser.setUsername(mockUsername);
        mockUser.setName("Test User");
        mockUser.setNickname("testuser");
        mockUser.setRole(mockUserRole);
        
        // Setup mock post
        mockPost = Post.builder()
                .id(testPostId)
                .userProfile(mockUser)
                .userProfileId(testUserId)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .createdAt(now)
                .likes(new ArrayList<>())
                .build();
    }

    // ==================== GET ALL POSTS ====================
    
    @Test
    void getAllPosts_shouldReturnAllNonDeletedPosts() {
        // Given
        Post deletedPost = Post.builder()
                .id(UUID.randomUUID())
                .userProfile(mockUser)
                .userProfileId(testUserId)
                .caption("Deleted")
                .deletedAt(LocalDateTime.now())
                .likes(new ArrayList<>())
                .build();
        
        when(postRepository.findAll()).thenReturn(Arrays.asList(mockPost, deletedPost));
        
        // When
        List<PostResponseDTO> result = postRestService.getAllPosts();
        
        // Then
        assertEquals(1, result.size());
        assertEquals(testPostId, result.get(0).getId());
        assertNotNull(result.get(0).getTimeAgo());
        verify(postRepository, times(1)).findAll();
    }
    
    @Test
    void getAllPosts_shouldReturnEmptyListWhenNoPosts() {
        // Given
        when(postRepository.findAll()).thenReturn(new ArrayList<>());
        
        // When
        List<PostResponseDTO> result = postRestService.getAllPosts();
        
        // Then
        assertTrue(result.isEmpty());
        verify(postRepository, times(1)).findAll();
    }

    // ==================== GET POST BY USER ID ====================
    
    @Test
    void getPostByUserId_shouldReturnUserPosts() {
        // Given
        when(postRepository.findByUserProfileId(testUserId)).thenReturn(Arrays.asList(mockPost));
        
        // When
        List<PostResponseDTO> result = postRestService.getPostByUserId(testUserId);
        
        // Then
        assertEquals(1, result.size());
        assertEquals(testUserId, result.get(0).getUserProfileId());
        verify(postRepository, times(1)).findByUserProfileId(testUserId);
    }
    
    // @Test
    // void getPostByUserId_shouldFilterDeletedPosts() {
    //     // Given
    //     Post deletedPost = Post.builder()
    //             .id(UUID.randomUUID())
    //             .userProfile(mockUser)
    //             .userProfileId(testUserId)
    //             .deletedAt(LocalDateTime.now())
    //             .likes(new ArrayList<>())
    //             .build();
        
    //     when(postRepository.findByUserProfileId(testUserId))
    //             .thenReturn(Arrays.asList(mockPost, deletedPost));
        
    //     // When
    //     List<PostResponseDTO> result = postRestService.getPostByUserId(testUserId);
        
    //     // Then
    //     assertEquals(1, result.size());
    //     assertNull(result.get(0).getTimeAgo().contains("Unknown") ? null : result.get(0));
    // }

    // ==================== GET POST BY DATE ====================
    
    @Test
    void getPostByDate_shouldReturnPostsOnSpecificDate() {
        // Given
        String dateString = "2025-01-15";
        LocalDate date = LocalDate.parse(dateString);
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);
        
        when(postRepository.findByCreatedAtBetween(startOfDay, endOfDay))
                .thenReturn(Arrays.asList(mockPost));
        
        // When
        List<PostResponseDTO> result = postRestService.getPostByDate(dateString);
        
        // Then
        assertEquals(1, result.size());
        verify(postRepository, times(1)).findByCreatedAtBetween(startOfDay, endOfDay);
    }

    // ==================== GET POST BY USER ID AND DATE ====================
    
    @Test
    void getPostByUserIdAndDate_shouldReturnFilteredPosts() {
        // Given
        String dateString = "2025-01-15";
        LocalDate date = LocalDate.parse(dateString);
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);
        
        when(postRepository.findByUserProfileIdAndCreatedAtBetween(testUserId, startOfDay, endOfDay))
                .thenReturn(Arrays.asList(mockPost));
        
        // When
        List<PostResponseDTO> result = postRestService.getPostByUserIdAndDate(testUserId, dateString);
        
        // Then
        assertEquals(1, result.size());
        assertEquals(testUserId, result.get(0).getUserProfileId());
    }

    // ==================== GET POST BY ID ====================
    
    @Test
    void getPostById_shouldReturnPost() {
        // Given
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertNotNull(result);
        assertEquals(testPostId, result.getId());
        assertEquals("Test Caption", result.getCaption());
    }
    
    @Test
    void getPostById_shouldReturnNullWhenNotFound() {
        // Given
        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertNull(result);
    }

    // ==================== CREATE POST ====================
    
    @Test
    void createPost_shouldCreateNewPost() {
        // Given
        CreatePostRequestDTO dto = new CreatePostRequestDTO();
        dto.setImageUrl("https://example.com/new.jpg");
        dto.setCaption("New Post");
        
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
            Post post = invocation.getArgument(0);
            post.setId(testPostId);
            post.setCreatedAt(now);
            return post;
        });
        
        // When
        PostResponseDTO result = postRestService.createPost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals("New Post", result.getCaption());
        assertEquals(testUserId, result.getUserProfileId());
        verify(postRepository, times(1)).save(any(Post.class));
    }
    
    @Test
    void createPost_shouldThrowExceptionWhenUserNotFound() {
        // Given
        CreatePostRequestDTO dto = new CreatePostRequestDTO();
        dto.setCaption("Test");
        
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(null);
        
        // When & Then
        assertThrows(UsernameNotFoundException.class, () -> postRestService.createPost(dto));
    }

    // ==================== UPDATE POST ====================
    
    @Test
    void updatePost_ownerCanUpdateOwnPost() {
        // Given
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        dto.setCaption("Updated Caption");
        dto.setImageUrl("https://example.com/updated.jpg");
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        PostResponseDTO result = postRestService.updatePost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals("Updated Caption", result.getCaption());
        verify(postRepository, times(1)).save(any(Post.class));
    }
    
    @Test
    void updatePost_adminCanUpdateAnyPost() {
        // Given
        UserProfile adminUser = new UserProfile();
        adminUser.setId(UUID.randomUUID());
        adminUser.setUsername("admin");
        adminUser.setName("Admin User");
        adminUser.setNickname("admin");
        adminUser.setRole(mockAdminRole);
        
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        dto.setCaption("Admin Updated");
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        PostResponseDTO result = postRestService.updatePost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals("Admin Updated", result.getCaption());
    }
    
    @Test
    void updatePost_adminCanChangePostOwner() {
        // Given
        UserProfile adminUser = new UserProfile();
        adminUser.setId(UUID.randomUUID());
        adminUser.setUsername("admin");
        adminUser.setRole(mockAdminRole);
        
        UserProfile newOwner = new UserProfile();
        UUID newOwnerId = UUID.randomUUID();
        newOwner.setId(newOwnerId);
        newOwner.setName("New Owner");
        
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        dto.setUserProfileId(newOwnerId);
        dto.setCaption("Changed Owner");
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        when(userProfileRepository.findById(newOwnerId)).thenReturn(Optional.of(newOwner));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        PostResponseDTO result = postRestService.updatePost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals(newOwnerId, result.getUserProfileId());
    }
    
    @Test
    void updatePost_shouldThrowExceptionWhenNotAuthorized() {
        // Given
        UserProfile otherUser = new UserProfile();
        otherUser.setId(UUID.randomUUID());
        otherUser.setUsername("otheruser");
        otherUser.setRole(mockUserRole);
        
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        dto.setCaption("Unauthorized");
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn("otheruser");
        when(userProfileRepository.findByUsername("otheruser")).thenReturn(otherUser);
        
        // When & Then
        assertThrows(SecurityException.class, () -> postRestService.updatePost(dto));
    }
    
    @Test
    void updatePost_shouldThrowExceptionWhenPostNotFound() {
        // Given
        UpdatePostRequestDTO dto = new UpdatePostRequestDTO();
        dto.setId(testPostId);
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(EntityNotFoundException.class, () -> postRestService.updatePost(dto));
    }

    // ==================== DELETE POST ====================
    
    @Test
    void deletePost_ownerCanDeleteOwnPost() {
        // Given
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        postRestService.deletePost(testPostId);
        
        // Then
        verify(postRepository, times(1)).save(argThat(post -> post.getDeletedAt() != null));
    }
    
    @Test
    void deletePost_adminCanDeleteAnyPost() {
        // Given
        UserProfile adminUser = new UserProfile();
        adminUser.setId(UUID.randomUUID());
        adminUser.setUsername("admin");
        adminUser.setRole(mockAdminRole);
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        postRestService.deletePost(testPostId);
        
        // Then
        verify(postRepository, times(1)).save(any(Post.class));
    }
    
    @Test
    void deletePost_shouldThrowExceptionWhenNotAuthorized() {
        // Given
        UserProfile otherUser = new UserProfile();
        otherUser.setId(UUID.randomUUID());
        otherUser.setUsername("otheruser");
        otherUser.setRole(mockUserRole);
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn("otheruser");
        when(userProfileRepository.findByUsername("otheruser")).thenReturn(otherUser);
        
        // When & Then
        assertThrows(SecurityException.class, () -> postRestService.deletePost(testPostId));
    }
    
    @Test
    void deletePost_shouldThrowExceptionWhenPostNotFound() {
        // Given
        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(EntityNotFoundException.class, () -> postRestService.deletePost(testPostId));
    }

    // ==================== LIKE POST ====================
    
    @Test
    void likePost_shouldAddLikeWhenNotLiked() {
        // Given
        LikePostRequestDTO dto = new LikePostRequestDTO();
        dto.setId(testPostId);
        
        mockPost.setLikes(new ArrayList<>());
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        PostResponseDTO result = postRestService.likePost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.getLikeCount());
        assertTrue(result.getLikes().contains("testuser"));
    }
    
    @Test
    void likePost_shouldRemoveLikeWhenAlreadyLiked() {
        // Given
        LikePostRequestDTO dto = new LikePostRequestDTO();
        dto.setId(testPostId);
        
        List<UserProfile> likes = new ArrayList<>();
        likes.add(mockUser);
        mockPost.setLikes(likes);
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn(mockUsername);
        when(userProfileRepository.findByUsername(mockUsername)).thenReturn(mockUser);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        PostResponseDTO result = postRestService.likePost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals(0, result.getLikeCount());
    }
    
    @Test
    void likePost_adminCanLikeAsAnotherUser() {
        // Given
        UserProfile adminUser = new UserProfile();
        adminUser.setId(UUID.randomUUID());
        adminUser.setUsername("admin");
        adminUser.setRole(mockAdminRole);
        
        UserProfile targetUser = new UserProfile();
        UUID targetUserId = UUID.randomUUID();
        targetUser.setId(targetUserId);
        targetUser.setNickname("targetuser");
        
        LikePostRequestDTO dto = new LikePostRequestDTO();
        dto.setId(testPostId);
        dto.setUserProfileId(targetUserId);
        
        mockPost.setLikes(new ArrayList<>());
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        when(userProfileRepository.findById(targetUserId)).thenReturn(Optional.of(targetUser));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        PostResponseDTO result = postRestService.likePost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.getLikeCount());
        assertTrue(result.getLikes().contains("targetuser"));
    }
    
    @Test
    void likePost_shouldThrowExceptionWhenPostNotFound() {
        // Given
        LikePostRequestDTO dto = new LikePostRequestDTO();
        dto.setId(testPostId);
        
        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(EntityNotFoundException.class, () -> postRestService.likePost(dto));
    }

    // ==================== TIME AGO CALCULATIONS ====================
    
    @Test
    void mapToPostResponseDTO_shouldCalculateTimeAgoJustNow() {
        // Given
        mockPost.setCreatedAt(LocalDateTime.now().minusMinutes(30));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertEquals("Just Now", result.getTimeAgo());
    }
    
    @Test
    void mapToPostResponseDTO_shouldCalculateTimeAgoHours() {
        // Given
        mockPost.setCreatedAt(LocalDateTime.now().minusHours(5));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertTrue(result.getTimeAgo().contains("hour"));
    }
    
    @Test
    void mapToPostResponseDTO_shouldCalculateTimeAgoDays() {
        // Given
        mockPost.setCreatedAt(LocalDateTime.now().minusDays(3));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertTrue(result.getTimeAgo().contains("day"));
    }
    
    @Test
    void mapToPostResponseDTO_shouldCalculateTimeAgoWeeks() {
        // Given
        mockPost.setCreatedAt(LocalDateTime.now().minusWeeks(2));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertTrue(result.getTimeAgo().contains("week"));
    }
    
    @Test
    void mapToPostResponseDTO_shouldCalculateTimeAgoMonths() {
        // Given
        mockPost.setCreatedAt(LocalDateTime.now().minusMonths(6));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertTrue(result.getTimeAgo().contains("month"));
    }
    
    @Test
    void mapToPostResponseDTO_shouldCalculateTimeAgoYears() {
        // Given
        mockPost.setCreatedAt(LocalDateTime.now().minusYears(2));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertTrue(result.getTimeAgo().contains("year"));
    }
    
    @Test
    void mapToPostResponseDTO_shouldHandleNullUserProfile() {
        // Given
        mockPost.setUserProfile(null);
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertEquals("Unknown User", result.getUserProfileName());
    }
    
    @Test
    void mapToPostResponseDTO_shouldHandleNullCreatedAt() {
        // Given
        mockPost.setCreatedAt(null);
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertEquals("Unknown time", result.getTimeAgo());
    }
    
    @Test
    void mapToPostResponseDTO_shouldHandleNullLikes() {
        // Given
        mockPost.setLikes(null);
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(mockPost));
        
        // When
        PostResponseDTO result = postRestService.getPostById(testPostId);
        
        // Then
        assertEquals(0, result.getLikeCount());
        assertTrue(result.getLikes().isEmpty());
    }
}