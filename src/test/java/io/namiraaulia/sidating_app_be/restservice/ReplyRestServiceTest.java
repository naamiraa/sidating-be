package io.namiraaulia.sidating_app_be.restservice;

import io.namiraaulia.sidating_app_be.model.Reply;
import io.namiraaulia.sidating_app_be.repository.ReplyRepository;
import io.namiraaulia.sidating_app_be.restdto.external.PostDTO;
import io.namiraaulia.sidating_app_be.restdto.request.reply.CreateReplyRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.reply.UpdateReplyRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.reply.ReplyResponseDTO;
import io.namiraaulia.sidating_app_be.security.jwt.JwtUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReplyRestServiceTest {

    @Mock
    private ReplyRepository replyRepository;

    @Mock
    private ExternalApiService externalApiService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private ReplyRestService replyRestService;

    private UUID userId;
    private UUID postId;
    private Reply reply;
    private PostDTO postDTO;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        postId = UUID.randomUUID();

        reply = Reply.builder()
                .id(UUID.randomUUID())
                .userProfileId(userId)
                .postId(postId)
                .content("Hello World")
                .userProfileName("Namira")
                .userProfileUsername("namiraaulia")
                .build();

        postDTO = new PostDTO();
        // tambahkan getter/setter di PostDTO kalau belum ada

        // Mock SecurityContext
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.getDetails()).thenReturn(userId);
        when(authentication.isAuthenticated()).thenReturn(true);
    }

    @Test
    void testGetAllReplies() {
        when(replyRepository.findAll()).thenReturn(List.of(reply));
        when(externalApiService.getPost(any(UUID.class))).thenReturn(postDTO);

        List<ReplyResponseDTO> replies = replyRestService.getAllReplies();
        assertEquals(1, replies.size());
        assertEquals("Hello World", replies.get(0).getContent());
    }

    @Test
    void testGetReplyById() {
        when(replyRepository.findById(any(UUID.class))).thenReturn(Optional.of(reply));
        when(externalApiService.getPost(any(UUID.class))).thenReturn(postDTO);

        ReplyResponseDTO response = replyRestService.getReplyById(UUID.randomUUID());
        assertNotNull(response);
        assertEquals("Hello World", response.getContent());
    }

    @Test
    void testCreateReply() {
        CreateReplyRequestDTO dto = new CreateReplyRequestDTO();
        dto.setPostId(postId);
        dto.setContent("New Reply");

        when(externalApiService.getPost(postId)).thenReturn(postDTO);
        when(replyRepository.save(any(Reply.class))).thenReturn(reply);
        when(jwtUtils.getUserNameFromJwtToken(any())).thenReturn("namiraaulia");
        when(jwtUtils.getNameFromJwtToken(any())).thenReturn("Namira");

        // Mock header token
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer faketoken");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        ReplyResponseDTO response = replyRestService.createReply(dto);
        assertNotNull(response);
        assertEquals("Namira", response.getUserProfileName());
    }

    @Test
    void testUpdateReplyByOwner() {
        UpdateReplyRequestDTO dto = new UpdateReplyRequestDTO();
        dto.setContent("Updated content");

        when(replyRepository.findById(any(UUID.class))).thenReturn(Optional.of(reply));
        when(replyRepository.save(any(Reply.class))).thenReturn(reply);
        when(externalApiService.getPost(any(UUID.class))).thenReturn(postDTO);

        ReplyResponseDTO response = replyRestService.updateReply(reply.getId(), dto);
        assertNotNull(response);
    }

    @Test
    void testDeleteReplyByOwner() {
        when(replyRepository.findById(any(UUID.class))).thenReturn(Optional.of(reply));
        doNothing().when(replyRepository).delete(reply);

        assertDoesNotThrow(() -> replyRestService.deleteReply(reply.getId()));
    }

    // @Test
    // void testHasRoleAdminTrue() {
    //     GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_Admin");
    //     when(authentication.getAuthorities()).thenReturn(List.of(authority));

    //     boolean result = invokeHasRole("Admin");
    //     assertTrue(result);
    // }

    // @Test
    // void testHasRoleAdminFalse() {
    //     GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_User");
    //     when(authentication.getAuthorities()).thenReturn(List.of(authority));

    //     boolean result = invokeHasRole("Admin");
    //     assertFalse(result);
    // }

    // Helper untuk akses private method
    private boolean invokeHasRole(String role) {
        try {
            var method = ReplyRestService.class.getDeclaredMethod("hasRole", String.class);
            method.setAccessible(true);
            return (boolean) method.invoke(replyRestService, role);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
