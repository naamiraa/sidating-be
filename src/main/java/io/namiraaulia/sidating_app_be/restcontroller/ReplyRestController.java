package io.namiraaulia.sidating_app_be.restcontroller;
 
import io.namiraaulia.sidating_app_be.restdto.request.reply.CreateReplyRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.reply.UpdateReplyRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.BaseResponseDTO;
import io.namiraaulia.sidating_app_be.restdto.response.reply.ReplyResponseDTO;
import io.namiraaulia.sidating_app_be.restservice.ReplyRestService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
 
import java.util.Date;
import java.util.List;
import java.util.UUID;
 
@RestController
@RequestMapping("/api/replies")
public class ReplyRestController {
 
    @Autowired
    private ReplyRestService replyRestService;
 
    @GetMapping
    public ResponseEntity<BaseResponseDTO<List<ReplyResponseDTO>>> getAllReplies(
            @RequestParam(required = false) UUID postId) {
 
        var baseResponseDTO = new BaseResponseDTO<List<ReplyResponseDTO>>();
 
        List<ReplyResponseDTO> replies;
 
        if (postId != null) {
            replies = replyRestService.getRepliesByPostId(postId);
        } else {
            replies = replyRestService.getAllReplies();
        }
 
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(replies);
        baseResponseDTO.setMessage("Replies retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
 
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<ReplyResponseDTO>> getReplyById(@PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<ReplyResponseDTO>();
 
        ReplyResponseDTO reply = replyRestService.getReplyById(id);
 
        if (reply == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Reply with id " + id + " not found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
 
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(reply);
        baseResponseDTO.setMessage("Reply retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
 
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<ReplyResponseDTO>> createReply(
            @Valid @RequestBody CreateReplyRequestDTO createReplyRequestDTO,
            BindingResult bindingResult) {
 
        var baseResponseDTO = new BaseResponseDTO<ReplyResponseDTO>();
 
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
 
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
 
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
 
        try {
            ReplyResponseDTO reply = replyRestService.createReply(createReplyRequestDTO);
 
            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setData(reply);
            baseResponseDTO.setMessage("Reply created successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
 
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to create reply: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


   @PutMapping("/update/{id}")
    public ResponseEntity<BaseResponseDTO<ReplyResponseDTO>> updateReply(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateReplyRequestDTO updateReplyRequestDTO,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<ReplyResponseDTO>();
        
        if (bindingResult.hasFieldErrors()) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Validation failed: " + bindingResult.getFieldError().getDefaultMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            ReplyResponseDTO reply = replyRestService.updateReply(id, updateReplyRequestDTO);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(reply);
            baseResponseDTO.setMessage("Reply updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
            
        } catch (EntityNotFoundException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } catch (SecurityException e) {
            baseResponseDTO.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to update reply: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponseDTO<String>> deleteReply(@PathVariable UUID id) {
        
        var baseResponseDTO = new BaseResponseDTO<String>();

        try {
            replyRestService.deleteReply(id);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData("Reply deleted successfully");
            baseResponseDTO.setMessage("Reply deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        } catch (EntityNotFoundException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } catch (SecurityException e) {
            baseResponseDTO.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to delete reply: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}