// package io.namiraaulia.sidating_app_be.controller;

// import io.namiraaulia.sidating_app_be.dto.post.CreatePostDto;
// import io.namiraaulia.sidating_app_be.dto.post.ReadPostDto;
// import io.namiraaulia.sidating_app_be.dto.post.UpdatePostDto;
// import io.namiraaulia.sidating_app_be.model.Post;
// import io.namiraaulia.sidating_app_be.model.UserProfile;
// import io.namiraaulia.sidating_app_be.service.PostService;
// import io.namiraaulia.sidating_app_be.service.UserProfileService;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
// import org.springframework.test.web.servlet.MockMvc;

// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.List;
// import java.util.UUID;

// import static org.mockito.ArgumentMatchers.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
// import static org.hamcrest.Matchers.*;

// @Disabled
// @WebMvcTest(PostController.class)
// class PostControllerTest_ {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private UserProfileService userProfileService;

//     @MockBean
//     private PostService postService;

//     @MockBean
//     private JpaMetamodelMappingContext jpaMetamodelMappingContext;

//     private UUID existingUserId;
//     private UUID existingPostId;
//     private UUID fakeUserId = UUID.randomUUID();
//     private Post post;
//     private UserProfile user;


//     @BeforeEach
//     void setUp() {
//         existingUserId = UUID.randomUUID();
//         existingPostId = UUID.randomUUID();

//         user = UserProfile.builder()
//                 .id(existingUserId)
//                 .name("Namira Aulia")
//                 .nickname("Namira")
//                 .birthdate(LocalDate.of(2004, 8, 16))
//                 .hobbies("Coding")
//                 .gender("FEMALE")
//                 .location("Jakarta")
//                 .bio("Information System Student")
//                 .email("namira@example.com")
//                 .phoneNumber("081234567890")
//                 .interests("Technology, AI")
//                 .createdAt(LocalDateTime.now())
//                 .updatedAt(LocalDateTime.now())
//                 .isActive(true)
//                 .build();

//         post = Post.builder()
//                 .id(existingPostId)
//                 .userProfile(user)
//                 .userProfileId(existingUserId)
//                 .caption("Initial Post!")
//                 .createdAt(LocalDateTime.now())
//                 .build();

//         ReadPostDto postDto = ReadPostDto.builder()
//                 .id(post.getId())
//                 .caption(post.getCaption())
//                 .imageUrl(post.getImageUrl())
//                 .userProfileId(user.getId())
//                 .build();

//         List<UserProfile> profiles = List.of(user);
//         List<ReadPostDto> posts = List.of(postDto);

//         // ✅ mock yang dipakai controller
//         when(postService.getAllPostDto(any(), anyString())).thenReturn(posts);

//         when(userProfileService.getAllUserProfile()).thenReturn(profiles);
//         when(userProfileService.getUserProfile(existingUserId)).thenReturn(user);
//         when(postService.getPost(any(UUID.class))).thenAnswer(invocation -> {
//                 UUID id = invocation.getArgument(0);
//                 if (id.equals(existingPostId)) return post;
//                 return null;
//         });

//         when(postService.createPost(any(CreatePostDto.class))).thenReturn(post);
//         when(postService.updatePost(any(UpdatePostDto.class))).thenReturn(post);
//         when(postService.deletePost(existingPostId)).thenReturn(post);
//         when(postService.likePost(eq(existingPostId), eq(existingUserId))).thenReturn(post);
//         when(postService.likePost(eq(existingPostId), eq(fakeUserId))).thenReturn(null);
//         when(postService.createPost(argThat(p -> fakeUserId.equals(p.getUserProfileId())))).thenReturn(null);
//         when(postService.updatePost(argThat(p -> fakeUserId.equals(p.getUserProfileId())))).thenReturn(null);
//     }


//     @Test
//     void testGetAllPosts() throws Exception {
//         mockMvc.perform(get("/posts").param("userId", existingUserId.toString()))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("posts/view-all"))
//                 .andExpect(model().attributeExists("posts"))
//                 .andExpect(model().attribute("posts", hasSize(1)))
//                 .andExpect(model().attributeExists("selectedUser"))
//                 .andExpect(model().attributeExists("selectedSort"));
//     }



//     @Test
//     void testGetPostByIdFound() throws Exception {
//         mockMvc.perform(get("/posts/" + existingPostId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("posts/detail"))
//                 .andExpect(model().attributeExists("post"));
//     }


//     @Test
//     void testGetPostByIdNotFound() throws Exception {
//         UUID fakePostId = UUID.randomUUID();
//         mockMvc.perform(get("/posts/" + fakePostId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attributeExists("title"))
//                 .andExpect(model().attributeExists("message"));
//     }


//     @Test
//     void testFormCreatePost() throws Exception {
//         mockMvc.perform(get("/posts/create"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("posts/form"))
//                 .andExpect(model().attribute("isEdit", false))
//                 .andExpect(model().attributeExists("postDto"))
//                 .andExpect(model().attributeExists("userProfiles"));
//     }


//     @Test
//     void testCreatePostSuccess() throws Exception {
//         mockMvc.perform(post("/posts/create")
//                         .param("userProfileId", existingUserId.toString())
//                         .param("caption", "New Post Caption")
//                         .param("imageUrl", "http://example.com/test.jpg")) 
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
//     }


//     @Test
//     void testGetAllPostsSortedDesc() throws Exception {
//         mockMvc.perform(get("/posts")
//                         .param("userId", existingUserId.toString())
//                         .param("sort", "desc"))
//                         .andExpect(status().isOk())
//                         .andExpect(view().name("posts/view-all"))
//                         .andExpect(model().attributeExists("posts"))
//                         .andExpect(model().attributeExists("userProfiles"))
//                         .andExpect(model().attributeExists("selectedUser"))
//                         .andExpect(model().attributeExists("selectedSort"));          
//     }


//     @Test
//     void testCreatePostFail() throws Exception {
//         mockMvc.perform(post("/posts/create")
//                         .param("userProfileId", fakeUserId.toString())
//                         .param("caption", "Invalid Post")
//                         .param("imageUrl", "invalid image Url"))
//                 .andExpect(status().isOk())      
//                 .andExpect(view().name("posts/form"));
//     }


//     @Test
//     void testFormUpdatePostFound() throws Exception {
//         mockMvc.perform(get("/posts/update/" + existingPostId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("posts/form"))
//                 .andExpect(model().attribute("isEdit", true))
//                 .andExpect(model().attributeExists("postDto"))
//                 .andExpect(model().attributeExists("userProfiles"))
//                 .andExpect(model().attribute("postId", existingPostId.toString()));
//     }


//     @Test
//     void testFormUpdatePostNotFound() throws Exception {
//         UUID fakePostId = UUID.randomUUID();
//         mockMvc.perform(get("/posts/update/" + fakePostId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attributeExists("title"))
//                 .andExpect(model().attributeExists("message"));
//     }


//     @Test
//     void testUpdatePostSuccess() throws Exception {
//         mockMvc.perform(put("/posts/update/" + existingPostId)
//                         .param("userProfileId", existingUserId.toString())
//                         .param("caption", "Updated Post")
//                         .param("imageUrl", "http://example.com/updated.jpg"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
//     }
   
//     @Test
//     void testUpdatePostFail() throws Exception {
//         mockMvc.perform(put("/posts/update/" + existingPostId)
//                         .param("userProfileId", fakeUserId.toString())
//                         .param("caption", "Does not exist")
//                         .param("imageUrl", "Doesn't exist"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("posts/form"));
//     }



//     @Test
//     void testDeletePostFound() throws Exception {
//         mockMvc.perform(delete("/posts/delete/" + existingPostId))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
//     }


//     @Test
//     void testDeletePostNotFound() throws Exception {
//         UUID fakePostId = UUID.randomUUID();
//         mockMvc.perform(delete("/posts/delete/" + fakePostId))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
//     }


//     @Test
//     void testLikePostSuccess() throws Exception {
//         mockMvc.perform(post("/posts/" + existingPostId + "/like")
//                         .param("userId", existingUserId.toString()))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts/" + existingPostId));              
//     }


//     @Test
//     void testLikePostFail() throws Exception {
//         mockMvc.perform(post("/posts/" + existingPostId + "/like")
//                         .param("userId", fakeUserId.toString()))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts/" + existingPostId));
//     }
// }


