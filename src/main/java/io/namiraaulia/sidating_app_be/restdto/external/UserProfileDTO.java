package io.namiraaulia.sidating_app_be.restdto.external;
 
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
import java.time.LocalDate;
import java.util.UUID;
 
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {
    private UUID id;
    private String username;
    private String name;
    private String nickname;
    private LocalDate birthdate;
    private String hobbies;
    private String gender;
    private String location;
    private String bio;
    private String email;
    private String phoneNumber;
    private String interests;
    private boolean isActive;

    private String roleName;
}