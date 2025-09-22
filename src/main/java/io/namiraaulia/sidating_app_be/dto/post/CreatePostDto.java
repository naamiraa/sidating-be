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
// public class CreatePostDto {
//     @NotEmpty
//     private String caption;

//     @NotEmpty
//     private String imageUrl;

//     private UUID userProfileId;
// }


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostDto {
    @NotNull(message = "User is required")
    private UUID userProfileId;

    @NotEmpty(message = "Caption is required")
    @Size(min = 1, max = 500, message = "Caption must be between 1 and 500 characters")
    private String caption;

    @NotEmpty(message = "Image URL is required")
    @Pattern(regexp = "^(https?)://.*\\.(jpg|jpeg|png|gif|bmp|webp)$", 
             message = "Image URL must be a valid URL ending with image extension")
    private String imageUrl;
}