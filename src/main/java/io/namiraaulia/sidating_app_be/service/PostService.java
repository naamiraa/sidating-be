package io.namiraaulia.sidating_app_be.service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import io.namiraaulia.sidating_app_be.dto.post.CreatePostDto;
import io.namiraaulia.sidating_app_be.dto.post.ReadPostDto;
import io.namiraaulia.sidating_app_be.dto.post.UpdatePostDto;
import io.namiraaulia.sidating_app_be.model.Post;


public interface PostService {

    Post createPost(CreatePostDto createPostDto);

    List<Post> getAllPost(UUID userId, String sort);

    Post getPost(UUID id);

    Post updatePost(UpdatePostDto updatePostDto);

    Post deletePost(UUID id);

    Post likePost(UUID postId, UUID userId);

    // New methods for ReadPostDto
    List<ReadPostDto> getAllPostDto(UUID userId, String sort);
    ReadPostDto getPostDto(UUID id);
    
    // Helper method
    String calculateTimeAgo(LocalDateTime createdAt);

}
