package io.namiraaulia.sidating_app_be.dto.post;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

// @Data
// @Builder
// @NoArgsConstructor
// @AllArgsConstructor
// public class UpdatePostDto {
//     private UUID id;

//     private UUID userProfileId;

//     @NotEmpty
//     private String caption;

//     private String imageUrl;
// }


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePostDto {
    @NotNull(message = "Post ID is required")
    private UUID id;

    @NotNull(message = "User is required")
    private UUID userProfileId;

    @NotEmpty(message = "Caption cannot be empty")
    @Size(min = 1, max = 500, message = "Caption must be between 1 and 500 characters")
    private String caption;

    @NotEmpty(message = "Image URL cannot be empty")
    @Pattern(regexp = "^(https?)://.*\\.(jpg|jpeg|png|gif|bmp|webp)$", 
             message = "Image URL must be a valid URL ending with image extension")
    private String imageUrl;
}