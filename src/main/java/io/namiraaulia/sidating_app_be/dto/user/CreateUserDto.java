package io.namiraaulia.sidating_app_be.dto.user;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserDto {
    @NotEmpty()
    private String name;

    @NotEmpty()
    private String nickname;

    @DateTimeFormat(pattern = "yyyy-mm-dd")
    private LocalDate birthdate;

    private String hobbies;

    private String gender;

    private String location;

    private String bio;

    @NotEmpty
    private String email;

    @NotEmpty
    private String phoneNumber;

    private String interests;

    private boolean isActive;

}
