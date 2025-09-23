package io.namiraaulia.sidating_app_be.repository;

import io.namiraaulia.sidating_app_be.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;


public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    List<UserProfile> findByDeletedAtIsNull();

    
    // New search methods using Derived Query
    List<UserProfile> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name);
    
    // Alternative search methods (optional, bisa pilih salah satu)
    List<UserProfile> findByNameContainingIgnoreCase(String name);
    List<UserProfile> findByNameContaining(String name);
    
    // Count method for search results
    Long countByNameContainingIgnoreCaseAndDeletedAtIsNull(String name);

}
