package io.namiraaulia.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class LikePostRequestDTO {

    @NotNull(message = "Post ID cannot be null")
    private UUID id;

    // @NotNull(message = "UserProfile ID is required")
    // private UUID userProfileId;
    private UUID userProfileId;
}
