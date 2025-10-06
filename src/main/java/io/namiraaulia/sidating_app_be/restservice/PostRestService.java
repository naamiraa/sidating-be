package io.namiraaulia.sidating_app_be.restservice;

// import io.namiraaulia.sidating_app_be.restdto.request.post.*;
import io.namiraaulia.sidating_app_be.restdto.response.post.PostResponseDTO;

import java.util.List;
import java.util.UUID;

public interface PostRestService {

    List<PostResponseDTO> getAllPosts();

    List<PostResponseDTO> getPostByUserId(UUID userId);

    List<PostResponseDTO> getPostByDate(String dateString);

    List<PostResponseDTO> getPostByUserIdAndDate(UUID userId, String dateString);

    // PostResponseDTO getPostById(UUID id);

    // PostResponseDTO createPost(CreatePostRequestDTO createPostRequestDTO);

    // PostResponseDTO updatePost(UpdatePostRequestDTO updatePostRequestDTO);

    // void deletePost(DeletePostRequestDTO deletePostRequestDTO);

    // void likePost(LikePostRequestDTO likePostRequestDTO);
}
