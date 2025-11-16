package io.namiraaulia.sidating_app_be.restdto.request.reply;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateReplyRequestDTO {
    
    @NotBlank(message = "Content is required")
    private String content;
}