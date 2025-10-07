package io.namiraaulia.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class DeletePostRequestDTO {

    @NotNull(message = "Post ID must not be null")
    private UUID id;
}
