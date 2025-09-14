package io.namiraaulia.sidating_app_be.service;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


import org.springframework.stereotype.Service;


import io.namiraaulia.sidating_app_be.model.UserProfile;


@Service
public class UserProfileServiceImpl implements UserProfileService {
    private final List<UserProfile> userProfileDB = new ArrayList<>();


    @Override
    public UserProfile createUserProfile(UserProfile userProfile) {
        userProfile.setId(UUID.randomUUID());
        userProfile.setCreatedAt(LocalDate.now());
        userProfile.setUpdatedAt(LocalDate.now());
        userProfileDB.add(userProfile);


        return userProfile;
    }


    @Override
    public List<UserProfile> getAllUserProfile() {
        return userProfileDB;
    }


    @Override
    public UserProfile getUserProfile(UUID id) {
        for (UserProfile userProfile : userProfileDB) {
            if (id.equals(userProfile.getId())) {
                return userProfile;
            }
        }
        return null;
    }


    @Override
    public UserProfile updateUserProfile(UserProfile updatedUserProfile) {
        for (int i = 0; i < userProfileDB.size(); i++) {
            if (userProfileDB.get(i).getId().equals(updatedUserProfile.getId())) {
                updatedUserProfile.setId(updatedUserProfile.getId());
                updatedUserProfile.setCreatedAt(userProfileDB.get(i).getCreatedAt());
                updatedUserProfile.setUpdatedAt(LocalDate.now());
                userProfileDB.set(i, updatedUserProfile);
                return updatedUserProfile;
            }
        }
        return null;
    }


    @Override
    public UserProfile deleteProfile(UUID id) {
        for (UserProfile userProfile : userProfileDB) {
            if (id.equals(userProfile.getId())) {
                UserProfile deletedUserProfile = userProfile;
                userProfileDB.remove(userProfile);
                return deletedUserProfile;
            }
        }
        return null;
    }
}
