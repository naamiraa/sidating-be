package io.namiraaulia.sidating_app_be.repository;

import io.namiraaulia.sidating_app_be.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;


public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    List<UserProfile> findByDeletedAtIsNull();

}
