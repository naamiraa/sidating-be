package io.namiraaulia.sidating_app_be.service;


import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import io.namiraaulia.sidating_app_be.dto.user.CreateUserDto;
import io.namiraaulia.sidating_app_be.dto.user.ReadUserProfileDto;
import io.namiraaulia.sidating_app_be.dto.user.UpdateUserDto;
import io.namiraaulia.sidating_app_be.model.UserProfile;


public interface UserProfileService {
   
    UserProfile createUserProfile(CreateUserDto createUserDto);

    List<UserProfile> getAllUserProfile();
   
    UserProfile getUserProfile(UUID id);

    UserProfile updateUserProfile(UpdateUserDto updateUserDto);

    UserProfile deleteProfile(UUID id);

    int getRandomMatchScore(UUID userId1, UUID userId2);

    String getMatchMessage(int score);

    String getMatchImage(int score);

    // New method for ReadUserProfileDto
    List<ReadUserProfileDto> getAllUserProfileDto();
    ReadUserProfileDto getUserProfileDto(UUID id);
    
    // Helper methods
    Integer calculateAge(LocalDate birthdate);
    String getAgeGroup(Integer age);


    // New search methods
    List<ReadUserProfileDto> searchUserProfileByName(String searchQuery);
    Long countUserProfileByName(String searchQuery);


}
