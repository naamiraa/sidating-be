package io.namiraaulia.sidating_app_be.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.UUID;

// @Data
// @Builder
// @AllArgsConstructor
// @NoArgsConstructor
// public class UpdateUserDto {
//     @NotNull
//     private UUID id;

//     @NotEmpty()
//     private String name;

//     @NotEmpty()
//     private String nickname;

//     @DateTimeFormat(pattern = "yyyy-mm-dd")
//     private LocalDate birthdate;

//     private String hobbies;

//     private String gender;

//     private String location;

//     private String bio;

//     @NotEmpty
//     private String email;

//     @NotEmpty
//     private String phoneNumber;

//     private String interests;

//     private boolean isActive;

// }


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserDto {
    @NotNull(message = "User ID is required")
    private UUID id;

    @NotEmpty(message = "Name is required")
    private String name;

    @NotEmpty(message = "Nickname is required")
    private String nickname;

    @NotNull(message = "Birthdate is required")
    @Past(message = "Birthdate must be in the past")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthdate;

    @NotEmpty(message = "Hobbies is required")
    private String hobbies;

    @NotEmpty(message = "Gender is required")
    private String gender;

    @NotEmpty(message = "Location is required")
    private String location;

    @NotEmpty(message = "Bio is required")
    private String bio;

    @NotEmpty(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotEmpty(message = "Phone number is required")
    private String phoneNumber;

    @NotEmpty(message = "Interests is required")
    private String interests;

    @NotNull(message = "Active status is required")
    private Boolean isActive;
}