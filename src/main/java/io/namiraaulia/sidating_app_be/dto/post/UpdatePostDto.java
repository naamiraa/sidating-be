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
public class UpdatePostDto {
    private UUID id;

    private UUID userProfileId;

    @NotEmpty
    private String caption;

    private String imageUrl;
}
