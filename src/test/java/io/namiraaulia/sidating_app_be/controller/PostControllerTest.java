package io.namiraaulia.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.model.UserProfile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PostController.class)
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserProfileController userProfileController;

    @Autowired
    private PostController postController;

    private UUID existingUserProfileId;
    private UUID existingPostId;
    private UUID fakeId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        // dummy user
        UserProfile dummyUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Namira Aulia")
                .nickname("Namira")
                .gender("FEMALE")
                .location("Jakarta")
                .email("namira@example.com")
                .phoneNumber("081234567890")
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .isActive(true)
                .build();

        Mockito.when(userProfileController.getAllProfiles())
                .thenReturn(List.of(dummyUser));

        // dummy post
        Post dummyPost = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(dummyUser.getId())
                .userProfile(dummyUser)
                .imageUrl("http://example.com/imagetest.jpg")
                .caption("Hello world!")
                .createdAt(LocalDateTime.now())
                .build();

        // tambahkan ke postController
        postController.getAllPosts().add(dummyPost);

        existingUserProfileId = dummyPost.getUserProfileId();
        existingPostId = dummyPost.getId();
    }


    @Test
    void testGetAllPosts() throws Exception {
        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/view-all"))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attribute("sort", "desc")); 
    }


    @Test
    void testGetPostByIdFound() throws Exception {
        mockMvc.perform(get("/posts/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/detail"))
                .andExpect(model().attributeExists("post"));
    }

    @Test
    void testGetPostByIdNotFound() throws Exception {
        mockMvc.perform(get("/posts/" + fakeId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testFormCreatePost() throws Exception {
        mockMvc.perform(get("/posts/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    void testCreatePost() throws Exception {
        mockMvc.perform(post("/posts/create")
                        .param("userProfileId", existingUserProfileId.toString())
                        .param("imageUrl", "http://example.com/imagetest.jpg")
                        .param("caption", "New Post Caption"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testFormEditPostFound() throws Exception {
        mockMvc.perform(get("/posts/update/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    void testFormEditPostNotFound() throws Exception {
        mockMvc.perform(get("/posts/update/" + fakeId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdatePostFound() throws Exception {
        mockMvc.perform(put("/posts/update/" + existingPostId)
                        .param("userProfileId", existingUserProfileId.toString())
                        .param("imageUrl", "http://example.com/updatedtest.jpg")
                        .param("caption", "Updated Caption"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }
    
    @Test
    void testUpdatePostNotFound() throws Exception {
        mockMvc.perform(put("/posts/update/" + fakeId)
                        .param("userProfileId", existingUserProfileId.toString())
                        .param("imageUrl", "http://example.com/notfoundtest.jpg")
                        .param("caption", "Does not exist"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }


    @Test
    void testDeletePostFound() throws Exception {
        mockMvc.perform(delete("/posts/delete/" + existingPostId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testDeletePostNotFound() throws Exception {
        mockMvc.perform(delete("/posts/delete/" + fakeId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }
}
