package io.namiraaulia.sidating_app_be.restdto.response.userprofile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data

public class UserProfileResponseDTO {
    private UUID id;

    // P07
    private String username;
    private String roleName;
    // ---


    private String name;
    private String nickname;
    private LocalDate birthdate;
    private Integer age; // Dihitung dari birthdate
    private String ageGroup; // Kategori umur (18-25, 26-35, 36-45, 45+)
    private String hobbies;
    private String gender;
    private String location;
    private String bio;
    private String email;
    private String phoneNumber;
    private String interests;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isActive;
}
