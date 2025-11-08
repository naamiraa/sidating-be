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
import io.namiraaulia.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.post.*;
import jakarta.persistence.EntityNotFoundException;


import io.namiraaulia.sidating_app_be.security.jwt.JwtUtils;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Service
public class PostRestServiceImpl implements PostRestService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private JwtUtils jwtUtils;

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
        // 1. Ambil user yang login
        UserProfile userProfile = getAuthenticatedUser();

        // 2. Buat post
        Post post = Post.builder()
                // .id(UUID.randomUUID()) 
                .userProfile(userProfile)
                .userProfileId(userProfile.getId())
                .imageUrl(dto.getImageUrl())
                .caption(dto.getCaption())
                // .createdAt(LocalDateTime.now()) 
                .build();

        Post savedPost = postRepository.save(post);
        return mapToPostResponseDTO(savedPost);
    }



    @Override
    public PostResponseDTO updatePost(UpdatePostRequestDTO dto) {
        Post post = postRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Post not found with id: " + dto.getId()));

        UserProfile user = getAuthenticatedUser();

        boolean isOwner = post.getUserProfile().getId().equals(user.getId());
        boolean isAdmin = user.getRole().getRoleName().equalsIgnoreCase("Admin");

        if (!isOwner && !isAdmin) {
            throw new SecurityException("You are not authorized to edit this post.");
        }

        // Cek apakah user adalah Admin DAN dia mengirim userProfileId
        if (isAdmin && dto.getUserProfileId() != null) {
            // Cek apakah ID pemilik baru berbeda dari ID pemilik lama
            if (!dto.getUserProfileId().equals(post.getUserProfileId())) {
                // Cari pemilik baru di database
                UserProfile newOwner = userProfileRepository.findById(dto.getUserProfileId())
                        .orElseThrow(() -> new EntityNotFoundException("New owner (UserProfile) not found with id: " + dto.getUserProfileId()));
                
                // Ganti pemilik post
                post.setUserProfile(newOwner);
                post.setUserProfileId(newOwner.getId());
            }
        }


        if (dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) {
            post.setImageUrl(dto.getImageUrl());
        }
        if (dto.getCaption() != null && !dto.getCaption().isBlank()) {
            post.setCaption(dto.getCaption());
        }

        Post updatedPost = postRepository.save(post);
        return mapToPostResponseDTO(updatedPost);
    }



    
    @Override
    public void deletePost(UUID postId) { 
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found with id: " + postId));

        //ambil user yang login
        UserProfile user = getAuthenticatedUser();

        boolean isOwner = post.getUserProfile().getId().equals(user.getId());
        boolean isAdmin = user.getRole().getRoleName().equalsIgnoreCase("Admin");

        if (!isOwner && !isAdmin) {
            throw new SecurityException("You are not authorized to delete this post.");
        }

        post.setDeletedAt(LocalDateTime.now());
        postRepository.save(post);
    }
    


    @Override
    public PostResponseDTO likePost(LikePostRequestDTO likePostRequestDTO) {
        Post post = postRepository.findById(likePostRequestDTO.getId())
                .orElseThrow(() -> new EntityNotFoundException("Post not found"));

        UserProfile user = getAuthenticatedUser(); 
        
        if (user.getRole().getRoleName().equals("Admin") && likePostRequestDTO.getUserProfileId() != null) {
            // admin like pake nama user lain
            user = userProfileRepository.findById(likePostRequestDTO.getUserProfileId())
                .orElseThrow(() -> new EntityNotFoundException("User (from Admin) not found"));
        }


        List<UserProfile> likes = post.getLikes();
        if (likes.contains(user)) {
            likes.remove(user); // unlike
        } else {
            likes.add(user); // like
        }

        Post savedPost = postRepository.save(post);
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


    /**
     * Helper untuk ambil UserProfile dari user yang sedang login via JWT.
     */
    private UserProfile getAuthenticatedUser() {
        // ambil username dari token JWT
        String currentUsername = jwtUtils.getCurrentUsername();
        UserProfile authUser = userProfileRepository.findByUsername(currentUsername);
        if(authUser == null) {
            throw new UsernameNotFoundException("Authenticated user not found.");
        }
        
        return authUser;
    }
}