package io.namiraaulia.sidating_app_be.restcontroller;

import io.namiraaulia.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.BaseResponseDTO;
import io.namiraaulia.sidating_app_be.restdto.response.post.*;

import io.namiraaulia.sidating_app_be.restservice.PostRestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api")
public class PostRestController {
    @Autowired
    private PostRestService postRestService;


    public static final String BASE_URL = "/posts";
    public static final String VIEW_POST_DETAIL = BASE_URL + "/{id}";
    public static final String CREATE_POST = BASE_URL + "/create";
    public static final String UPDATE_POST = BASE_URL + "/update";
    public static final String DELETE_POST = BASE_URL + "/delete";
    public static final String LIKE_POST = BASE_URL + "/like";


    @GetMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> getAllPost(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String date
            ) {
        var baseResponseDTO = new BaseResponseDTO<List<PostResponseDTO>>();

        List<PostResponseDTO> posts;

        if (userId != null && date != null) {
            posts = postRestService.getPostByUserIdAndDate(userId, date);
        }

        else if (userId != null) {
            posts = postRestService.getPostByUserId(userId);
        }

        else if (date != null) {
            posts = postRestService.getPostByDate(date);
        }

        else {
            posts = postRestService.getAllPosts();
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(posts);
        baseResponseDTO.setMessage("Posts retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }



    @GetMapping(VIEW_POST_DETAIL)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> getPostDetail(@PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        PostResponseDTO post = postRestService.getPostById(id);

        if (post == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Post not found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(post);
        baseResponseDTO.setMessage("Post Retreived Successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }



    @PostMapping(CREATE_POST)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> createPost(
            @Valid @RequestBody CreatePostRequestDTO createPostRequestDTO,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        // Validasi field kosong
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getFieldErrors().forEach(err -> errorMessages.append(err.getDefaultMessage()).append("; "));

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        // Simpan post
        PostResponseDTO post = postRestService.createPost(createPostRequestDTO);

        // Kalau user ga ketemu
        if (post == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Failed to create post: User Not Found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        // Kalau berhasil
        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setMessage("Post created sucesfully");
        baseResponseDTO.setData(post);
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }


    @PutMapping(UPDATE_POST)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> updatePost(
            @Valid @RequestBody UpdatePostRequestDTO updatePostRequestDTO,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        // Validasi field id
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getFieldErrors().forEach(err -> errorMessages.append(err.getDefaultMessage()).append("; "));

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        // Update post
        PostResponseDTO updatedPost = postRestService.updatePost(updatePostRequestDTO);

        // Kalau post ga ditemukan
        if (updatedPost == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Failed to update post: Post with the given ID was not found.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        // Kalau berhasil
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Post updated successfully.");
        baseResponseDTO.setData(updatedPost);
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @DeleteMapping(DELETE_POST)
    public ResponseEntity<BaseResponseDTO<Void>> deletePost(
            @Valid @RequestBody DeletePostRequestDTO deletePostRequestDTO,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<Void>();

        // Validasi field kosong
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getFieldErrors().forEach(err -> errorMessages.append(err.getDefaultMessage()).append("; "));

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            postRestService.deletePost(deletePostRequestDTO);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post deleted successfully (soft delete).");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        } catch (RuntimeException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
    }


    @PostMapping(LIKE_POST)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> likePost(
        @Valid @RequestBody LikePostRequestDTO request,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();
        
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getFieldErrors().forEach(err -> 
                errorMessages.append(err.getDefaultMessage()).append("; ")
            );
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            // Return post setelah like
            PostResponseDTO updatedPost = postRestService.likePost(request);
            
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post liked/unliked successfully.");
            baseResponseDTO.setData(updatedPost); // Kirim data post yang sudah diupdate
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
            
        } catch (jakarta.persistence.EntityNotFoundException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Failed to process like post request.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/random")
    public ResponseEntity<?> random() {
        Random random = new Random();
        var theBoolean = random.nextBoolean();
        if(theBoolean){
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }
    
}
