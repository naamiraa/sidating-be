package io.namiraaulia.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class CreatePostRequestDTO {
    // @NotNull(message = "UserProfileId is required")
    // private UUID userProfileId;

    @NotBlank(message = "ImageUrl is required")
    private String imageUrl;

    @NotBlank(message = "Caption is required")
    private String caption;
}
