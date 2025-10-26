package io.namiraaulia.sidating_app_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.repository.PostRepository;
import io.namiraaulia.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.post.*;
import jakarta.persistence.EntityNotFoundException;

@Service
public class PostRestServiceImpl implements PostRestService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Override
    public List<PostResponseDTO> getAllPosts() {
        List<Post> posts = postRepository.findAll();
    
        // Filter soft delete
        return posts.stream()
                .filter(post -> post.getDeletedAt() == null)
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUserId(UUID userId) {
        List<Post> posts = postRepository.findByUserProfileId(userId);
        return posts.stream()
                .filter(post -> post.getDeletedAt() == null)
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByDate(String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByCreatedAtBetween(startOfDay, endOfDay);
        return posts.stream()
                .filter(post -> post.getDeletedAt() == null) 
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUserIdAndDate(UUID userId, String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByUserProfileIdAndCreatedAtBetween(userId, startOfDay, endOfDay);
        return posts.stream()
                .filter(post -> post.getDeletedAt() == null) 
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }


    @Override
    public PostResponseDTO getPostById(UUID id) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return null;
        }
        return mapToPostResponseDTO(post);
    }

    
    @Override
    public PostResponseDTO createPost(CreatePostRequestDTO dto) {
        var userProfile = userProfileRepository.findById(dto.getUserProfileId()).orElse(null);
        if (userProfile == null) {
            return null; 
        }

        Post post = Post.builder()
                .id(UUID.randomUUID())
                .userProfile(userProfile)
                .userProfileId(dto.getUserProfileId())
                .imageUrl(dto.getImageUrl())
                .caption(dto.getCaption())
                .createdAt(LocalDateTime.now())
                .build();

        Post savedPost = postRepository.save(post);
        return mapToPostResponseDTO(savedPost);
    }


    @Override
    public PostResponseDTO updatePost(UpdatePostRequestDTO dto) {
        var post = postRepository.findById(dto.getId()).orElse(null);
        if (post == null) {
            return null;
        }

        if (dto.getUserProfileId() != null) {
            var userProfile = userProfileRepository.findById(dto.getUserProfileId()).orElse(null);
            if (userProfile != null) {
                post.setUserProfile(userProfile);
                post.setUserProfileId(dto.getUserProfileId());
            }
        }

        if (dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) {
            post.setImageUrl(dto.getImageUrl());
        }

        if (dto.getCaption() != null && !dto.getCaption().isBlank()) {
            post.setCaption(dto.getCaption());
        }

        post.setUpdatedAt(LocalDateTime.now());

        Post updatedPost = postRepository.save(post);
        return mapToPostResponseDTO(updatedPost);
    }



    @Override
    public void deletePost(DeletePostRequestDTO deletePostRequestDTO) {
        var post = postRepository.findById(deletePostRequestDTO.getId())
                .orElseThrow(() -> new RuntimeException("Post with the given ID was not found."));

        post.setDeletedAt(LocalDateTime.now());
        postRepository.save(post);
    }



    @Override
    public PostResponseDTO likePost(LikePostRequestDTO likePostRequestDTO) {
        // Ambil post
        Post post = postRepository.findById(likePostRequestDTO.getId())
            .orElseThrow(() -> new EntityNotFoundException("Post not found"));

        // Ambil user
        UserProfile user = userProfileRepository.findById(likePostRequestDTO.getUserProfileId())
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Cek apakah user sudah like sebelumnya
        List<UserProfile> likes = post.getLikes();
        if (likes.contains(user)) {
            likes.remove(user); // unlike
        } else {
            likes.add(user); // like
        }

        Post savedPost = postRepository.save(post);
        
        // Return post yang sudah diupdate
        return mapToPostResponseDTO(savedPost);
    }



    private PostResponseDTO mapToPostResponseDTO(Post post) {
        String userProfileName = "Unknown User";
        if (post.getUserProfile() != null) {
            userProfileName = post.getUserProfile().getName();
        }

        String timeAgo = "Unknown time";
        if (post.getCreatedAt() != null) {
            LocalDateTime now = LocalDateTime.now();
            long hours = ChronoUnit.HOURS.between(post.getCreatedAt(), now);
            long days = ChronoUnit.DAYS.between(post.getCreatedAt(), now);
            long weeks = days / 7;
            long months = days / 30;
            long years = days / 365;

            if (hours < 1) {
                timeAgo = "Just Now";
            } else if (hours < 24) {
                timeAgo = hours + " hour" + (hours > 1 ? "s" : "") + " ago";
            } else if (days < 7) {
                timeAgo = days + " day" + (days > 1 ? "s" : "") + " ago";
            } else if (weeks < 4) {
                timeAgo = weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
            } else if (months < 12) {
                timeAgo = months + " month" + (months > 1 ? "s" : "") + " ago";
            } else {
                timeAgo = years + " year" + (years > 1 ? "s" : "") + " ago";
            }
        }

        List<String> likes = new ArrayList<>();
        if (post.getLikes() != null) {
            for (UserProfile user : post.getLikes()) {
                likes.add(user.getNickname());
            }
        }

        return PostResponseDTO.builder()
                .id(post.getId())
                .userProfileId(post.getUserProfileId())
                .userProfileName(userProfileName)
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .createdAt(post.getCreatedAt())
                .likes(likes)
                .likeCount(likes.size())
                .timeAgo(timeAgo)
                .build();
    }
}