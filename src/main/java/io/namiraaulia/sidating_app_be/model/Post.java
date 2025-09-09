package io.namiraaulia.sidating_app_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Post {
    private UUID id;
    private UUID userProfileId;
    private UserProfile userProfile;
    private String imageUrl;
    private String caption;
    private LocalDateTime createdAt;
}
