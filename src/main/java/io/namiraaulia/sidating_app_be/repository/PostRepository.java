// package io.namiraaulia.sidating_app_be.repository;

// import io.namiraaulia.sidating_app_be.model.Post;
// import org.springframework.data.jpa.repository.JpaRepository;

// import java.util.UUID;
// import java.util.List;

// public interface PostRepository extends JpaRepository<Post, UUID> {
//     List<Post> findAllByUserProfileId(UUID userProfileId);
//     List<Post> findByDeletedAtIsNull(); 
//     List<Post> findByUserProfileIdAndDeletedAtIsNull(UUID userId);

// }


package io.namiraaulia.sidating_app_be.repository;

import io.namiraaulia.sidating_app_be.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

import java.time.LocalDateTime;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, UUID> {
    // List<Post> findAllByUserProfileId(UUID userProfileId);
    List<Post> findByUserProfileId(UUID userProfileId);
    List<Post> findByDeletedAtIsNull();
    List<Post> findByUserProfileIdAndDeletedAtIsNull(UUID userId);
    List<Post> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<Post> findByUserProfileIdAndCreatedAtBetween(UUID userId, LocalDateTime start, LocalDateTime end);
}
