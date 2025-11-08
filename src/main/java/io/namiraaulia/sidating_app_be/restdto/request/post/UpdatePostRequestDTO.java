package io.namiraaulia.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdatePostRequestDTO {
    @NotNull(message = "Post ID is required")
    private UUID id;

    @NotBlank(message = "ImageUrl is required")
    private String imageUrl;

    @NotBlank(message = "Caption is required")
    private String caption;

    private UUID userProfileId;
}
