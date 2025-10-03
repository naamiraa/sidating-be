package io.namiraaulia.sidating_app_be.service;

import io.namiraaulia.sidating_app_be.dto.post.CreatePostDto;
import io.namiraaulia.sidating_app_be.dto.post.ReadPostDto;
import io.namiraaulia.sidating_app_be.dto.post.UpdatePostDto;
import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.PostRepository;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserProfileService userProfileService;

    @InjectMocks
    private PostServiceImpl postService;

    private UserProfile user1, user2;
    private Post post1, post2, post3;
    private CreatePostDto createPostDto;
    private UpdatePostDto updatePostDto;
    private UUID user1Id, user2Id, post1Id, post2Id, post3Id;

    @BeforeEach
    void setUp() {
        user1Id = UUID.randomUUID();
        user2Id = UUID.randomUUID();
        post1Id = UUID.randomUUID();
        post2Id = UUID.randomUUID();
        post3Id = UUID.randomUUID();

        user1 = UserProfile.builder()
                .id(user1Id)
                .name("John Doe")
                .nickname("johndoe")
                .gender("MALE")
                .birthdate(LocalDate.of(1995, 5, 15))
                .email("john@example.com")
                .build();

        user2 = UserProfile.builder()
                .id(user2Id)
                .name("Jane Smith")
                .nickname("janesmith")
                .gender("FEMALE")
                .birthdate(LocalDate.of(1990, 3, 20))
                .email("jane@example.com")
                .build();

        post1 = Post.builder()
                .id(post1Id)
                .caption("First post")
                .imageUrl("https://example.com/image1.jpg")
                .userProfile(user1)
                .userProfileId(user1Id)
                .isActive(true)
                .likes(new ArrayList<>())
                .createdAt(LocalDateTime.now().minusHours(2))
                .updatedAt(LocalDateTime.now().minusHours(2))
                .build();

        post2 = Post.builder()
                .id(post2Id)
                .caption("Second post")
                .imageUrl("https://example.com/image2.jpg")
                .userProfile(user1)
                .userProfileId(user1Id)
                .isActive(true)
                .likes(new ArrayList<>(Arrays.asList(user2)))
                .createdAt(LocalDateTime.now().minusHours(1))
                .updatedAt(LocalDateTime.now().minusHours(1))
                .build();

        post3 = Post.builder()
                .id(post3Id)
                .caption("Third post")
                .imageUrl("https://example.com/image3.jpg")
                .userProfile(user2)
                .userProfileId(user2Id)
                .isActive(true)
                .likes(new ArrayList<>())
                .createdAt(LocalDateTime.now().minusMinutes(30))
                .updatedAt(LocalDateTime.now().minusMinutes(30))
                .build();

        createPostDto = CreatePostDto.builder()
                .userProfileId(user1Id)
                .caption("New post caption")
                .imageUrl("https://example.com/new-image.jpg")
                .build();

        updatePostDto = UpdatePostDto.builder()
                .id(post1Id)
                .caption("Updated caption")
                .imageUrl("https://example.com/updated-image.jpg")
                .userProfileId(user2Id)
                .build();
    }

    // Test createPost
    @Test
    void testCreatePost_Success() {
        when(userProfileService.getUserProfile(user1Id)).thenReturn(user1);
        when(postRepository.save(any(Post.class))).thenReturn(post1);

        Post result = postService.createPost(createPostDto);

        assertNotNull(result);
        assertEquals(post1.getCaption(), result.getCaption());
        assertEquals(post1.getImageUrl(), result.getImageUrl());
        assertEquals(user1Id, result.getUserProfileId());
        verify(userProfileService, times(1)).getUserProfile(user1Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testCreatePost_UserNotFound() {
        when(userProfileService.getUserProfile(user1Id)).thenReturn(null);

        Post result = postService.createPost(createPostDto);

        assertNull(result);
        verify(userProfileService, times(1)).getUserProfile(user1Id);
        verify(postRepository, never()).save(any(Post.class));
    }

    // Test getAllPost
    @Test
    void testGetAllPost_NoUserFilter_DescSort() {
        List<Post> posts = Arrays.asList(post3, post2, post1);
        when(postRepository.findByDeletedAtIsNull()).thenReturn(Arrays.asList(post1, post2, post3));

        List<Post> result = postService.getAllPost(null, "desc");

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(post3Id, result.get(0).getId()); 
        assertEquals(post2Id, result.get(1).getId());
        assertEquals(post1Id, result.get(2).getId());
        verify(postRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    void testGetAllPost_NoUserFilter_AscSort() {
        when(postRepository.findByDeletedAtIsNull()).thenReturn(Arrays.asList(post1, post2, post3));

        List<Post> result = postService.getAllPost(null, "asc");

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(post1Id, result.get(0).getId()); 
        assertEquals(post2Id, result.get(1).getId());
        assertEquals(post3Id, result.get(2).getId());
        verify(postRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    void testGetAllPost_WithUserFilter() {
        List<Post> user1Posts = Arrays.asList(post1, post2);
        when(postRepository.findByUserProfileIdAndDeletedAtIsNull(user1Id)).thenReturn(user1Posts);

        List<Post> result = postService.getAllPost(user1Id, "desc");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(post2Id, result.get(0).getId()); 
        assertEquals(post1Id, result.get(1).getId());
        verify(postRepository, times(1)).findByUserProfileIdAndDeletedAtIsNull(user1Id);
    }

    @Test
    void testGetAllPost_EmptyResult() {
        when(postRepository.findByDeletedAtIsNull()).thenReturn(Collections.emptyList());

        List<Post> result = postService.getAllPost(null, "desc");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(postRepository, times(1)).findByDeletedAtIsNull();
    }

    // Test getPost
    @Test
    void testGetPost_Success() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.of(post1));

        Post result = postService.getPost(post1Id);

        assertNotNull(result);
        assertEquals(post1Id, result.getId());
        assertEquals("First post", result.getCaption());
        verify(postRepository, times(1)).findById(post1Id);
    }

    @Test
    void testGetPost_NotFound() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.empty());

        Post result = postService.getPost(post1Id);

        assertNull(result);
        verify(postRepository, times(1)).findById(post1Id);
    }

    // Test updatePost
    @Test
    void testUpdatePost_Success_AllFields() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(user2);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.updatePost(updatePostDto);

        assertNotNull(result);
        assertEquals("Updated caption", result.getCaption());
        assertEquals("https://example.com/updated-image.jpg", result.getImageUrl());
        assertEquals(user2Id, result.getUserProfileId());
        assertEquals(user2, result.getUserProfile());
        assertNotNull(result.getUpdatedAt());
        verify(postRepository, times(1)).findById(post1Id);
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testUpdatePost_Success_OnlyCaption() {
        UpdatePostDto partialUpdateDto = UpdatePostDto.builder()
                .id(post1Id)
                .caption("Only caption updated")
                .build();

        when(postRepository.findById(post1Id)).thenReturn(Optional.of(post1));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.updatePost(partialUpdateDto);

        assertNotNull(result);
        assertEquals("Only caption updated", result.getCaption());
        assertEquals("https://example.com/image1.jpg", result.getImageUrl()); 
        assertEquals(user1Id, result.getUserProfileId()); 
        verify(postRepository, times(1)).findById(post1Id);
        verify(userProfileService, never()).getUserProfile(any(UUID.class));
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testUpdatePost_PostNotFound() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.empty());

        Post result = postService.updatePost(updatePostDto);

        assertNull(result);
        verify(postRepository, times(1)).findById(post1Id);
        verify(userProfileService, never()).getUserProfile(any(UUID.class));
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testUpdatePost_NewUserNotFound() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(null);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.updatePost(updatePostDto);

        assertNotNull(result);
        assertEquals("Updated caption", result.getCaption());
        assertEquals(user1Id, result.getUserProfileId()); 
        verify(postRepository, times(1)).findById(post1Id);
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    // Test deletePost
    @Test
    void testDeletePost_Success() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.of(post1));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.deletePost(post1Id);

        assertNotNull(result);
        assertNotNull(result.getDeletedAt());
        verify(postRepository, times(1)).findById(post1Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testDeletePost_PostNotFound() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.empty());

        Post result = postService.deletePost(post1Id);

        assertNull(result);
        verify(postRepository, times(1)).findById(post1Id);
        verify(postRepository, never()).save(any(Post.class));
    }

    // Test likePost
    @Test
    void testLikePost_Success_AddLike() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(user2);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.likePost(post1Id, user2Id);

        assertNotNull(result);
        assertEquals(1, result.getLikes().size());
        assertTrue(result.getLikes().contains(user2));
        verify(postRepository, times(1)).findById(post1Id);
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testLikePost_Success_RemoveLike() {
        // post2 already has user2 as a like
        when(postRepository.findById(post2Id)).thenReturn(Optional.of(post2));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(user2);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.likePost(post2Id, user2Id);

        assertNotNull(result);
        assertEquals(0, result.getLikes().size());
        assertFalse(result.getLikes().contains(user2));
        verify(postRepository, times(1)).findById(post2Id);
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testLikePost_NullLikes() {
        Post postWithNullLikes = Post.builder()
                .id(post1Id)
                .caption("Test")
                .userProfile(user1)
                .userProfileId(user1Id)
                .likes(null)
                .build();

        when(postRepository.findById(post1Id)).thenReturn(Optional.of(postWithNullLikes));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(user2);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.likePost(post1Id, user2Id);

        assertNotNull(result);
        assertNotNull(result.getLikes());
        assertEquals(1, result.getLikes().size());
        assertTrue(result.getLikes().contains(user2));
    }

    @Test
    void testLikePost_PostNotFound() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.empty());

        Post result = postService.likePost(post1Id, user2Id);

        assertNull(result);
        verify(postRepository, times(1)).findById(post1Id);
        verify(userProfileService, never()).getUserProfile(any(UUID.class));
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testLikePost_UserNotFound() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(null);

        Post result = postService.likePost(post1Id, user2Id);

        assertNull(result);
        verify(postRepository, times(1)).findById(post1Id);
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(postRepository, never()).save(any(Post.class));
    }

    // Test getAllPostDto
    @Test
    void testGetAllPostDto_Success() {
        List<Post> posts = Arrays.asList(post1, post2);
        when(postRepository.findByDeletedAtIsNull()).thenReturn(posts);

        List<ReadPostDto> result = postService.getAllPostDto(null, "desc");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Second post", result.get(0).getCaption()); 
        assertEquals("First post", result.get(1).getCaption()); 
        assertEquals("John Doe", result.get(0).getUserProfileName());
        assertEquals(1, result.get(0).getLikeCount());
        assertEquals(0, result.get(1).getLikeCount());
        verify(postRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    void testGetAllPostDto_WithUserFilter() {
        List<Post> posts = Arrays.asList(post1, post2);
        when(postRepository.findByUserProfileIdAndDeletedAtIsNull(user1Id)).thenReturn(posts);

        List<ReadPostDto> result = postService.getAllPostDto(user1Id, "asc");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("First post", result.get(0).getCaption()); 
        assertEquals("Second post", result.get(1).getCaption());
        verify(postRepository, times(1)).findByUserProfileIdAndDeletedAtIsNull(user1Id);
    }

    @Test
    void testGetAllPostDto_EmptyResult() {
        when(postRepository.findByDeletedAtIsNull()).thenReturn(Collections.emptyList());

        List<ReadPostDto> result = postService.getAllPostDto(null, "desc");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(postRepository, times(1)).findByDeletedAtIsNull();
    }

    // Test getPostDto
    @Test
    void testGetPostDto_Success() {
        when(postRepository.findById(post2Id)).thenReturn(Optional.of(post2));

        ReadPostDto result = postService.getPostDto(post2Id);

        assertNotNull(result);
        assertEquals(post2Id, result.getId());
        assertEquals("Second post", result.getCaption());
        assertEquals("John Doe", result.getUserProfileName());
        assertEquals(user1Id, result.getUserProfileId());
        assertEquals("https://example.com/image2.jpg", result.getImageUrl());
        assertEquals(1, result.getLikeCount());
        assertEquals(Arrays.asList("Jane Smith"), result.getLikes());
        assertNotNull(result.getTimeAgo());
        verify(postRepository, times(1)).findById(post2Id);
    }

    @Test
    void testGetPostDto_PostNotFound() {
        when(postRepository.findById(post1Id)).thenReturn(Optional.empty());

        ReadPostDto result = postService.getPostDto(post1Id);

        assertNull(result);
        verify(postRepository, times(1)).findById(post1Id);
    }

    // Test calculateTimeAgo
    @Test
    void testCalculateTimeAgo_JustNow() {
        LocalDateTime justNow = LocalDateTime.now().minusMinutes(30);
        String result = postService.calculateTimeAgo(justNow);
        assertEquals("Just Now", result);
    }

    @Test
    void testCalculateTimeAgo_Hours() {
        LocalDateTime twoHoursAgo = LocalDateTime.now().minusHours(2);
        String result = postService.calculateTimeAgo(twoHoursAgo);
        assertEquals("2 hours ago", result);
    }

    @Test
    void testCalculateTimeAgo_OneHour() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        String result = postService.calculateTimeAgo(oneHourAgo);
        assertEquals("1 hour ago", result);
    }

    @Test
    void testCalculateTimeAgo_Days() {
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        String result = postService.calculateTimeAgo(threeDaysAgo);
        assertEquals("3 days ago", result);
    }

    @Test
    void testCalculateTimeAgo_OneDay() {
        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
        String result = postService.calculateTimeAgo(oneDayAgo);
        assertEquals("1 day ago", result);
    }

    @Test
    void testCalculateTimeAgo_Weeks() {
        LocalDateTime twoWeeksAgo = LocalDateTime.now().minusWeeks(2);
        String result = postService.calculateTimeAgo(twoWeeksAgo);
        assertEquals("2 weeks ago", result);
    }

    @Test
    void testCalculateTimeAgo_OneWeek() {
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        String result = postService.calculateTimeAgo(oneWeekAgo);
        assertEquals("1 week ago", result);
    }

    @Test
    void testCalculateTimeAgo_Months() {
        LocalDateTime twoMonthsAgo = LocalDateTime.now().minusMonths(2);
        String result = postService.calculateTimeAgo(twoMonthsAgo);
        assertEquals("2 months ago", result);
    }

    @Test
    void testCalculateTimeAgo_OneMonth() {
        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        String result = postService.calculateTimeAgo(oneMonthAgo);
        assertEquals("1 month ago", result);
    }

    @Test
    void testCalculateTimeAgo_Years() {
        LocalDateTime twoYearsAgo = LocalDateTime.now().minusYears(2);
        String result = postService.calculateTimeAgo(twoYearsAgo);
        assertEquals("2 years ago", result);
    }

    @Test
    void testCalculateTimeAgo_OneYear() {
        LocalDateTime oneYearAgo = LocalDateTime.now().minusYears(1);
        String result = postService.calculateTimeAgo(oneYearAgo);
        assertEquals("1 year ago", result);
    }

    @Test
    void testCalculateTimeAgo_NullInput() {
        String result = postService.calculateTimeAgo(null);
        assertEquals("Unknown", result);
    }

    @Test
    void testCalculateTimeAgo_FutureDate() {
        LocalDateTime futureDate = LocalDateTime.now().plusHours(1);
        String result = postService.calculateTimeAgo(futureDate);
        assertEquals("Just Now", result); 
    }
}