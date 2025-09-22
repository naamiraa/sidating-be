package io.namiraaulia.sidating_app_be.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.namiraaulia.sidating_app_be.dto.user.CreateUserDto;
import io.namiraaulia.sidating_app_be.dto.user.UpdateUserDto;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;


@Service
public class UserProfileServiceImpl implements UserProfileService {
    @Autowired
    private UserProfileRepository userProfileRepository;

    @Override
    public UserProfile createUserProfile (CreateUserDto dto) {
        UserProfile userProfile = UserProfile.builder()
            .id(UUID.randomUUID())
            .name(dto.getName())
            .nickname(dto.getNickname())
            .birthdate(dto.getBirthdate())
            .hobbies(dto.getHobbies())
            .gender(dto.getGender())
            .location (dto.getLocation())
            .bio(dto.getBio())
            .email(dto.getEmail())
            .phoneNumber(dto.getPhoneNumber())
            .interests(dto.getInterests())
            .build();
        
            return userProfileRepository.save(userProfile);
    }


    @Override
    public List<UserProfile> getAllUserProfile() {
        return userProfileRepository.findByDeletedAtIsNull();
    }


    @Override
    public UserProfile getUserProfile(UUID id) {
        return userProfileRepository.findById(id).orElse(null);
    }


    // @Override
    // public UserProfile updateUserProfile(UserProfile updatedUserProfile) {
    //     for (int i = 0; i < userProfileDB.size(); i++) {
    //         if (userProfileDB.get(i).getId().equals(updatedUserProfile.getId())) {
    //             updatedUserProfile.setId(updatedUserProfile.getId());
    //             updatedUserProfile.setCreatedAt(userProfileDB.get(i).getCreatedAt());
    //             updatedUserProfile.setUpdatedAt(LocalDateTime.now());
    //             userProfileDB.set(i, updatedUserProfile);
    //             return updatedUserProfile;
    //         }
    //     }
    //     return null;
    // }


    @Override
    public UserProfile updateUserProfile(UpdateUserDto updateUserDto) {
        UserProfile userProfile = userProfileRepository.findById(updateUserDto.getId()).orElse(null);
        
        if (userProfile == null) return null;
        
        userProfile = userProfile.toBuilder()
            .id(updateUserDto.getId())
            .name(updateUserDto.getName())
            .nickname(updateUserDto.getNickname())
            .birthdate (updateUserDto.getBirthdate())
            .hobbies (updateUserDto.getHobbies())
            .gender (updateUserDto.getGender())
            .location(updateUserDto.getLocation())
            .bio(updateUserDto.getBio())
            .email(updateUserDto.getEmail())
            .phoneNumber(updateUserDto.getPhoneNumber())
            .interests (updateUserDto.getInterests())
            .isActive(updateUserDto.getIsActive())
            .build();
        return userProfileRepository.save(userProfile);
    }


    // @Override
    // public UserProfile deleteProfile(UUID id) {
    //     UserProfile userProfile = userProfileRepository.findById(id).orElse(null);
      
    //     if (userProfile == null) return null;
        
    //     userProfileRepository.delete(userProfile);
    //     return userProfile;
    // }

    @Override
    public UserProfile deleteProfile(UUID id) {
        UserProfile userProfile = userProfileRepository.findById(id).orElse(null);
        if (userProfile == null) return null;

        userProfile.setDeletedAt(LocalDateTime.now());
        return userProfileRepository.save(userProfile);
    }




    @Override
    public int getRandomMatchScore(UUID userId1, UUID userId2) {
        if (userId1 == null || userId2 == null) return -1;

        UserProfile user1 = getUserProfile(userId1);
        UserProfile user2 = getUserProfile(userId2);

        if (user1 == null || user2 == null) return -1;

        Random random = new Random();
        if (user1.getGender().equalsIgnoreCase(user2.getGender())) {
            return random.nextInt(51); // 0–50
        } else {
            return 50 + random.nextInt(51); // 50–100
        }
    }

    @Override
    public String getMatchMessage(int score) {
        if (score <= 50) return "Sebatas Teman";
        else if (score <= 70) return "Teman Sejati";
        else if (score <= 90) return "Cocok";
        else return "Cinta Abadi";
    }

    @Override
    public String getMatchImage(int score) {
        if (score <= 50) {
            return "https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg";
        } else if (score <= 70) {
            return "https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg";
        } else if (score <= 90) {
            return "https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg";
        } else {
            return "https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg";
        }
    }

}
