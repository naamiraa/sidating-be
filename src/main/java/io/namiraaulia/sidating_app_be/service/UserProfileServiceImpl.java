package io.namiraaulia.sidating_app_be.service;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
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

    @Override
    public int calculateMatchScore(UserProfile user1, UserProfile user2) {
        Random random = new Random();
        int score;

        if (user1.getGender().equalsIgnoreCase(user2.getGender())) {
            score = random.nextInt(51); // 0–50
        } else {
            score = 50 + random.nextInt(51); // 50–100
        }

        return score;
    }

    @Override
    public List<String> getMatchResult(int score) {
        List<String> result = new ArrayList<>();
        String message;
        String imageUrl;

        if (score <= 50) {
            message = "Sebatas Teman";
            imageUrl = "https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg";
        } else if (score <= 70) {
            message = "Teman Sejati";
            imageUrl = "https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg";
        } else if (score <= 90) {
            message = "Cocok";
            imageUrl = "https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg";
        } else {
            message = "Cinta Abadi";
            imageUrl = "https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg";
        }

        result.add(message);
        result.add(imageUrl);

        return result;
    }


}
