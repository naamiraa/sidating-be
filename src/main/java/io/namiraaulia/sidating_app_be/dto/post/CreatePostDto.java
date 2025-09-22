package io.namiraaulia.sidating_app_be.dto.post;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostDto {
    @NotEmpty
    private String caption;

    @NotEmpty
    private String imageUrl;

    private UUID userProfileId;
}
