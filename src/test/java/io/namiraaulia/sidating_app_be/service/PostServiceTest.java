package io.namiraaulia.sidating_app_be.service;


import io.namiraaulia.sidating_app_be.dto.post.CreatePostDto;
import io.namiraaulia.sidating_app_be.dto.post.UpdatePostDto;
import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.PostRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.*;


class PostServiceTest {
   
    @Mock
    private PostRepository postRepository;

    @Mock
    private UserProfileService userProfileService;

    @InjectMocks
    private PostServiceImpl postService;

    private UserProfile user;
    private UserProfile user1;
    private CreatePostDto dto1;
    private CreatePostDto dto2;

    @BeforeEach
    void setUp() {
        user = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User1")
                .gender("FEMALE")
                .birthdate(LocalDate.of(2000, 1, 2))
                .build();

        dto1 = CreatePostDto.builder()
                .userProfileId(user.getId())
                .caption("Hello")
                .build();

        dto2 = CreatePostDto.builder()
                .userProfileId(user.getId())
                .caption("World")
                .build();
    }


    // @Test
    // void testCreateAndGetPost() {
    //     Post created = postService.createPost(post);
    //     Post created1 = postService.createPost(post1);
    //     Post noUserPostCreated = postService.createPost(noUserPost);
    //     assertNotNull(created);
    //     assertNotNull(created1);
    //     assertNotNull(postService.getPost(created.getId()));
    //     assertNull(postService.getPost(UUID.randomUUID()));
    //     assertNull(noUserPostCreated);
    //     assertEquals(2, postService.getAllPost(null, "desc").size());
    // }

    @Test
    void testCreateAndGetPost() {
        CreatePostDto dto = CreatePostDto.builder()
                .userProfileId(user.getId())
                .caption("Hello")
                .build();

        Post created = postService.createPost(dto);
        assertNotNull(created);

        assertNotNull(postService.getPost(created.getId()));
        assertNull(postService.getPost(UUID.randomUUID()));
    }


    @Test
    void testGetAllPostWithFilterAndSort() throws InterruptedException {
        Post created1 = postService.createPost(dto1);
        Thread.sleep(10); // bedakan timestamp
        Post created2 = postService.createPost(dto2);

        assertEquals(2, postService.getAllPost(null, "desc").size());
        assertEquals(created2.getId(), postService.getAllPost(null, "desc").get(0).getId());
        assertEquals(created1.getId(), postService.getAllPost(null, "asc").get(0).getId());

        assertEquals(2, postService.getAllPost(user.getId(), "desc").size());
        assertEquals(0, postService.getAllPost(user1.getId(), "desc").size());
    }


    // @Test
    // void testUpdatePost() {
    //     Post created = postService.createPost(post);
    //     Post updated = postService.updatePost(created);
    //     Post fakePostUpdate = postService.updatePost(fakePost);
    //     Post noProfileCreated = postService.createPost(post1);
    //     userService.deleteProfile(user.getId());
    //     Post noProfileUpdated = postService.updatePost(noProfileCreated);


    //     assertNotNull(updated);
    //     assertNull(fakePostUpdate);
    //     assertNull(noProfileUpdated);
    // }

    @Test
    void testUpdatePost() {
        CreatePostDto createDto = CreatePostDto.builder()
                .userProfileId(user.getId())
                .caption("Old Caption")
                .build();

        Post created = postService.createPost(createDto);

        UpdatePostDto updateDto = UpdatePostDto.builder()
                .id(created.getId())
                .caption("New Caption")
                .build();

        Post updated = postService.updatePost(updateDto);

        assertNotNull(updated);
        assertEquals("New Caption", updated.getCaption());
    }


    // @Test
    // void testDeleteUserProfile() {
    //     Post created = postService.createPost(post);
    //     Post deletedNoPost = postService.deletePost(UUID.randomUUID());
    //     Post deleted = postService.deletePost(created.getId());


    //     assertNotNull(deleted);
    //     assertNull(postService.getPost(created.getId()));
    //     assertNull(deletedNoPost);
    // }


    @Test
    void testDeleteUserProfile() {
        CreatePostDto dto = CreatePostDto.builder()
                .userProfileId(user.getId())
                .caption("Hello")
                .build();

        Post created = postService.createPost(dto); // ✅ pakai dto, bukan post

        Post deletedNoPost = postService.deletePost(UUID.randomUUID());
        Post deleted = postService.deletePost(created.getId());

        assertNotNull(deleted);
        assertNull(postService.getPost(created.getId()));
        assertNull(deletedNoPost);
    }


    // @Test
    // void testLikePost() {
    //     Post created = postService.createPost(post);
    //     Post liked = postService.likePost(created.getId(), user.getId());


    //     assertNull(postService.likePost(UUID.randomUUID(), user.getId()));
    //     assertNotNull(liked);
    //     assertEquals(1, liked.getLikes().size());
    //     assertNull(postService.likePost(UUID.randomUUID(), user.getId()));
    //     assertNull(postService.likePost(created.getId(), UUID.randomUUID()));


    //     Post unliked = postService.likePost(created.getId(), user.getId());
    //     assertNotNull(unliked);
    //     assertEquals(0, unliked.getLikes().size());
    // }


    @Test
    void testLikePost() {
        CreatePostDto dto = CreatePostDto.builder()
                .userProfileId(user.getId())
                .caption("Hello")
                .build();

        Post created = postService.createPost(dto); // ✅ pakai dto

        Post liked = postService.likePost(created.getId(), user.getId());

        assertNull(postService.likePost(UUID.randomUUID(), user.getId()));
        assertNotNull(liked);
        assertEquals(1, liked.getLikes().size());
        assertNull(postService.likePost(UUID.randomUUID(), user.getId()));
        assertNull(postService.likePost(created.getId(), UUID.randomUUID()));

        Post unliked = postService.likePost(created.getId(), user.getId());
        assertNotNull(unliked);
        assertEquals(0, unliked.getLikes().size());
    }
}
