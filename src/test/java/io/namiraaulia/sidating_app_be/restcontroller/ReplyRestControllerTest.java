package io.namiraaulia.sidating_app_be.restcontroller;

import io.namiraaulia.sidating_app_be.restdto.request.reply.CreateReplyRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.reply.UpdateReplyRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.reply.ReplyResponseDTO;
import io.namiraaulia.sidating_app_be.restservice.ReplyRestService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReplyRestControllerTest {

    @Mock
    private ReplyRestService replyRestService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ReplyRestController replyRestController;

    private ReplyResponseDTO mockReply;
    private UUID mockId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockId = UUID.randomUUID();
        mockReply = new ReplyResponseDTO();
        mockReply.setId(mockId);
        mockReply.setContent("This is a reply");
        // mockReply.setCreatedAt(new LocalDate());
    }

    // GET all replies (no postId)
    @Test
    void testGetAllRepliesWithoutPostId() {
        when(replyRestService.getAllReplies()).thenReturn(List.of(mockReply));

        var response = replyRestController.getAllReplies(null);

        assertEquals(200, response.getBody().getStatus());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Replies retrieved successfully", response.getBody().getMessage());
    }

    // GET all replies with postId
    @Test
    void testGetAllRepliesWithPostId() {
        when(replyRestService.getRepliesByPostId(any())).thenReturn(List.of(mockReply));

        var response = replyRestController.getAllReplies(UUID.randomUUID());

        assertEquals(200, response.getBody().getStatus());
        assertEquals("Replies retrieved successfully", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());
    }

    // GET reply by ID (success)
    @Test
    void testGetReplyById_Success() {
        when(replyRestService.getReplyById(mockId)).thenReturn(mockReply);

        var response = replyRestController.getReplyById(mockId);

        assertEquals(200, response.getBody().getStatus());
        assertEquals(mockReply, response.getBody().getData());
    }

    // GET reply by ID (not found)
    @Test
    void testGetReplyById_NotFound() {
        when(replyRestService.getReplyById(mockId)).thenReturn(null);

        var response = replyRestController.getReplyById(mockId);

        assertEquals(404, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("not found"));
    }

    //  POST create reply (validation error)
    @Test
    void testCreateReply_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(
                List.of(new FieldError("objectName", "field", "must not be blank"))
        );

        var dto = new CreateReplyRequestDTO();
        var response = replyRestController.createReply(dto, bindingResult);

        assertEquals(400, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("must not be blank"));
    }

    //  POST create reply (success)
    @Test
    void testCreateReply_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(replyRestService.createReply(any())).thenReturn(mockReply);

        var dto = new CreateReplyRequestDTO();
        var response = replyRestController.createReply(dto, bindingResult);

        assertEquals(201, response.getBody().getStatus());
        assertEquals("Reply created successfully", response.getBody().getMessage());
        assertEquals(mockReply, response.getBody().getData());
    }

    //  POST create reply (internal error)
    @Test
    void testCreateReply_Exception() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(replyRestService.createReply(any())).thenThrow(new RuntimeException("unexpected error"));

        var dto = new CreateReplyRequestDTO();
        var response = replyRestController.createReply(dto, bindingResult);

        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to create reply"));
    }

    //  PUT update reply (validation failed)
    @Test
    void testUpdateReply_ValidationFailed() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldError()).thenReturn(new FieldError("obj", "field", "invalid"));

        var dto = new UpdateReplyRequestDTO();
        var response = replyRestController.updateReply(mockId, dto, bindingResult);

        assertEquals(400, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Validation failed"));
    }

    // PUT update reply (success)
    @Test
    void testUpdateReply_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(replyRestService.updateReply(any(), any())).thenReturn(mockReply);

        var dto = new UpdateReplyRequestDTO();
        var response = replyRestController.updateReply(mockId, dto, bindingResult);

        assertEquals(200, response.getBody().getStatus());
        assertEquals("Reply updated successfully", response.getBody().getMessage());
    }

    //  PUT update reply (entity not found)
    @Test
    void testUpdateReply_EntityNotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(replyRestService.updateReply(any(), any())).thenThrow(new EntityNotFoundException("not found"));

        var dto = new UpdateReplyRequestDTO();
        var response = replyRestController.updateReply(mockId, dto, bindingResult);

        assertEquals(404, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("not found"));
    }

    //  PUT update reply (forbidden)
    @Test
    void testUpdateReply_Forbidden() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(replyRestService.updateReply(any(), any())).thenThrow(new SecurityException("forbidden"));

        var dto = new UpdateReplyRequestDTO();
        var response = replyRestController.updateReply(mockId, dto, bindingResult);

        assertEquals(403, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("forbidden"));
    }

    //  PUT update reply (internal server error)
    @Test
    void testUpdateReply_InternalError() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(replyRestService.updateReply(any(), any())).thenThrow(new RuntimeException("error"));

        var dto = new UpdateReplyRequestDTO();
        var response = replyRestController.updateReply(mockId, dto, bindingResult);

        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to update reply"));
    }

    //  DELETE reply (success)
    @Test
    void testDeleteReply_Success() {
        doNothing().when(replyRestService).deleteReply(mockId);

        var response = replyRestController.deleteReply(mockId);

        assertEquals(200, response.getBody().getStatus());
        assertEquals("Reply deleted successfully", response.getBody().getMessage());
    }

    //  DELETE reply (entity not found)
    @Test
    void testDeleteReply_NotFound() {
        doThrow(new EntityNotFoundException("not found")).when(replyRestService).deleteReply(mockId);

        var response = replyRestController.deleteReply(mockId);

        assertEquals(404, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("not found"));
    }

    //  DELETE reply (forbidden)
    @Test
    void testDeleteReply_Forbidden() {
        doThrow(new SecurityException("forbidden")).when(replyRestService).deleteReply(mockId);

        var response = replyRestController.deleteReply(mockId);

        assertEquals(403, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("forbidden"));
    }

    //  DELETE reply (internal error)
    @Test
    void testDeleteReply_InternalError() {
        doThrow(new RuntimeException("unexpected")).when(replyRestService).deleteReply(mockId);

        var response = replyRestController.deleteReply(mockId);

        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to delete reply"));
    }
}
