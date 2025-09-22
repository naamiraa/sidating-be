package io.namiraaulia.sidating_app_be.service;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.Duration;

import org.springframework.stereotype.Service;

import io.namiraaulia.sidating_app_be.dto.post.CreatePostDto;
import io.namiraaulia.sidating_app_be.dto.post.ReadPostDto;
import io.namiraaulia.sidating_app_be.dto.post.UpdatePostDto;
import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.PostRepository;


@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserProfileService userProfileService;

    public PostServiceImpl(PostRepository postRepository, UserProfileService userProfileService) {
        this.postRepository = postRepository;
        this.userProfileService = userProfileService;
    }

    @Override
    public Post createPost(CreatePostDto dto) {
        UserProfile author = userProfileService.getUserProfile(dto.getUserProfileId());
        if (author == null) return null;

        Post post = Post.builder()
                .id(UUID.randomUUID())
                .caption(dto.getCaption())
                .imageUrl(dto.getImageUrl())
                .userProfile(author)
                .userProfileId(author.getId())
                .isActive(true)
                .build();

        return postRepository.save(post);
    }



    // @Override
    // public List<Post> getAllPost(UUID userId, String sort) {
    //     List<Post> posts;
    //     if (userId != null) {
    //         posts = postRepository.findAllByUserProfileId(userId);
    //     } else {
    //         posts = postRepository.findAll();
    //     }

    //     posts.sort((p1, p2) -> {
    //         if ("asc".equalsIgnoreCase(sort)) return p1.getCreatedAt().compareTo(p2.getCreatedAt());
    //         else return p2.getCreatedAt().compareTo(p1.getCreatedAt());
    //     });

    //     return posts;
    // }

    @Override
    public List<Post> getAllPost(UUID userId, String sort) {
        List<Post> filteredPosts;
        if (userId != null) {
            filteredPosts = postRepository.findByUserProfileIdAndDeletedAtIsNull(userId);
        } else {
            filteredPosts = postRepository.findByDeletedAtIsNull();
        }

        // sort
        filteredPosts = filteredPosts.stream()
                .sorted((p1, p2) -> "asc".equalsIgnoreCase(sort) ?
                        p1.getCreatedAt().compareTo(p2.getCreatedAt()) :
                        p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .toList();

        return filteredPosts;
    }


    @Override
    public Post getPost(UUID id) {
        return postRepository.findById(id).orElse(null);
    }


    // @Override
    // public Post updatePost(UpdatePostDto dto) {
    //     Post post = postRepository.findById(dto.getId()).orElse(null);
    //     if (post == null) return null;

    //     post.setCaption(dto.getCaption());
    //     if (dto.getImageUrl() != null) post.setImageUrl(dto.getImageUrl());
    //     post.setUpdatedAt(LocalDateTime.now());

    //     return postRepository.save(post);
    // }


    @Override
    public Post updatePost(UpdatePostDto dto) {
        Post post = postRepository.findById(dto.getId()).orElse(null);
        if (post == null) return null;

        post.setCaption(dto.getCaption());
        if (dto.getImageUrl() != null) post.setImageUrl(dto.getImageUrl());

        if (dto.getUserProfileId() != null) {
            UserProfile newAuthor = userProfileService.getUserProfile(dto.getUserProfileId());
            if (newAuthor != null) {
                post.setUserProfile(newAuthor);
                post.setUserProfileId(newAuthor.getId());
            }
        }

        post.setUpdatedAt(LocalDateTime.now());

        return postRepository.save(post);
    }



    // @Override
    // public Post deletePost(UUID id) {
    //     Post post = postRepository.findById(id).orElse(null);
    //     if (post == null) return null;

    //     postRepository.delete(post);
    //     return post;
    // }


    @Override
    public Post deletePost(UUID id) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) return null;

        post.setDeletedAt(LocalDateTime.now());
        return postRepository.save(post);
    }
    

    @Override
    public Post likePost(UUID postId, UUID userId) {
        Post post = getPost(postId);
        if (post == null) return null;

        UserProfile user = userProfileService.getUserProfile(userId);
        if (user == null) return null;

        if (post.getLikes() == null) post.setLikes(new ArrayList<>());

        boolean alreadyLiked = post.getLikes().stream()
                .anyMatch(u -> u.getId().equals(userId));
        if (!alreadyLiked) post.getLikes().add(user);
        else post.getLikes().removeIf(u -> u.getId().equals(userId));

        return postRepository.save(post);
    }


    @Override
    public List<ReadPostDto> getAllPostDto(UUID userId, String sort) {
        List<Post> posts = getAllPost(userId, sort); 
        return posts.stream()
                .map(this::convertToReadDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReadPostDto getPostDto(UUID id) {
        Post post = getPost(id); 
        if (post == null) return null;
        return convertToReadDto(post);
    }

    @Override
    public String calculateTimeAgo(LocalDateTime createdAt) {
        if (createdAt == null) return "Unknown";
        
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(createdAt, now);
        
        long minutes = duration.toMinutes();
        long hours = duration.toHours();
        long days = duration.toDays();
        
        if (minutes < 60) {
            return "Just Now";
        } else if (hours < 24) {
            return hours + " hour" + (hours == 1 ? "" : "s") + " ago";
        } else if (days < 7) {
            return days + " day" + (days == 1 ? "" : "s") + " ago";
        } else if (days < 30) {
            long weeks = days / 7;
            return weeks + " week" + (weeks == 1 ? "" : "s") + " ago";
        } else if (days < 365) {
            long months = days / 30;
            return months + " month" + (months == 1 ? "" : "s") + " ago";
        } else {
            long years = days / 365;
            return years + " year" + (years == 1 ? "" : "s") + " ago";
        }
    }

    private ReadPostDto convertToReadDto(Post post) {
        String timeAgo = calculateTimeAgo(post.getCreatedAt());
        
        // Get likes as list of user names
        List<String> likeNames = post.getLikes().stream()
                .map(userProfile -> userProfile.getName())
                .collect(Collectors.toList());
        
        return ReadPostDto.builder()
                .id(post.getId())
                .userProfileId(post.getUserProfile().getId())
                .userProfileName(post.getUserProfile().getName())
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .createdAt(post.getCreatedAt())
                .likes(likeNames)
                .likeCount(post.getLikes().size())
                .timeAgo(timeAgo)
                .build();
    }


}
