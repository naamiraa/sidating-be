package io.namiraaulia.sidating_app_be.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.namiraaulia.sidating_app_be.dto.user.CreateUserDto;
import io.namiraaulia.sidating_app_be.dto.user.ReadUserProfileDto;
import io.namiraaulia.sidating_app_be.dto.user.UpdateUserDto;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.service.UserProfileService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    // @GetMapping
    // public String getAllProfile(Model model) {
    //     List<UserProfile> userProfilesList = userProfileService.getAllUserProfile();
    //     model.addAttribute("userProfiles", userProfilesList);
    //     return "profile/view-all";
    // }


    
    // // UserProfileController - Update method getAllProfile
    // @GetMapping
    // public String getAllProfile(Model model) {
    //     List<ReadUserProfileDto> userProfilesList = userProfileService.getAllUserProfileDto();
    //     model.addAttribute("userProfiles", userProfilesList);
    //     return "profile/view-all";
    // }


    @GetMapping
    public String getAllProfile(
            @RequestParam(required = false) String search, 
            Model model) {
        
        List<ReadUserProfileDto> userProfilesList;
        Long totalCount;
        
        // Handle search
        if (search != null && !search.trim().isEmpty()) {
            userProfilesList = userProfileService.searchUserProfileByName(search);
            totalCount = userProfileService.countUserProfileByName(search);
            model.addAttribute("searchQuery", search.trim());
            model.addAttribute("searchResultCount", totalCount);
            model.addAttribute("isSearchResult", true);
        } else {
            // Default: tampilkan semua
            userProfilesList = userProfileService.getAllUserProfileDto();
            totalCount = (long) userProfilesList.size();
            model.addAttribute("isSearchResult", false);
        }
        
        model.addAttribute("userProfiles", userProfilesList);
        model.addAttribute("totalCount", totalCount);
        
        return "profile/view-all";
    }

    
    @GetMapping("/{id}")
    public String getProfileById(@PathVariable UUID id, Model model) {

        UserProfile userProfile = userProfileService.getUserProfile(id);

        if (userProfile == null){
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("userProfile", userProfile);
        return "profile/detail";
    }


    // @GetMapping("/create")
    // public String formProfile(Model model) {
    //     CreateUserDto createUserDto = CreateUserDto.builder()
    //         .isActive(true) // Default value
    //         .build();
            
    //     model.addAttribute("isEdit", false);
    //     model.addAttribute("userProfile", createUserDto);
    //     return "profile/form";
    // }

    @GetMapping("/create")
    public String formProfile(Model model) {
        CreateUserDto createUserDto = CreateUserDto.builder()
            .isActive(true) // Default value
            .build();
            
        model.addAttribute("isEdit", false);
        model.addAttribute("userProfile", createUserDto);
        return "profile/form";
    }


    // @PostMapping("/create")
    // public String createProfile(@Valid @ModelAttribute CreateUserDto createUserDto,
    //                             RedirectAttributes redirectAttributes) {
    //     UserProfile createdProfile = userProfileService.createUserProfile (createUserDto);
    //     redirectAttributes.addFlashAttribute("successMessage",
    //                 "Successfully create new profile with ID " + createdProfile.getId());
    //     return "redirect:/profile";
    // }

    @PostMapping("/create")
    public String createProfile(
            @Valid @ModelAttribute("userProfile") CreateUserDto createUserDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            // Kembalikan ke form kalau ada error
            model.addAttribute("isEdit", false);
            return "profile/form";
        }

        UserProfile createdProfile = userProfileService.createUserProfile(createUserDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Successfully created new profile with ID " + createdProfile.getId());
        return "redirect:/profile";
    }



    @GetMapping("/update/{id}")
    public String formEditProfile(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);
    
        if (userProfile == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }

        // Convert UserProfile to UpdateUserDto
        UpdateUserDto updateUserDto = UpdateUserDto.builder()
            .id(userProfile.getId())
            .name(userProfile.getName())
            .nickname(userProfile.getNickname())
            .birthdate(userProfile.getBirthdate())
            .hobbies(userProfile.getHobbies())
            .gender(userProfile.getGender())
            .location(userProfile.getLocation())
            .bio(userProfile.getBio())
            .email(userProfile.getEmail())
            .phoneNumber(userProfile.getPhoneNumber())
            .interests(userProfile.getInterests())
            .isActive(userProfile.getIsActive()) // Set default to true, or check what field name exists in UserProfile
            .build();

        model.addAttribute("isEdit", true);
        model.addAttribute("userProfile", updateUserDto);
        model.addAttribute("profileId", id);

        return "profile/form";
    }
   
    // @PutMapping("/update/{id}")
    // public String updateProfile(@PathVariable UUID id,
    //                             @Valid @ModelAttribute UpdateUserDto updateUserDto,
    //                             RedirectAttributes redirectAttributes) {
    //     UserProfile userProfile = userProfileService.updateUserProfile(updateUserDto);
    //     if (userProfile == null) {
    //         redirectAttributes.addFlashAttribute("errorMessage",
    //                 "Profile with ID " + id + " not found.");
    //     } else {
    //         redirectAttributes.addFlashAttribute("successMessage",
    //                 "Succesfully update profile with ID " + id);
    //     }
       
    //     return "redirect:/profile";
    // }


    @PutMapping("/update/{id}")
    public String updateProfile(
            @PathVariable UUID id,
            @Valid @ModelAttribute("userProfile") UpdateUserDto updateUserDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("profileId", id);
            return "profile/form";
        }

        UserProfile userProfile = userProfileService.updateUserProfile(updateUserDto);
        if (userProfile == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Profile with ID " + id + " not found.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully updated profile with ID " + id);
        }

        return "redirect:/profile";
    }

    @DeleteMapping("/delete/{id}")
    public String deleteProfile(@PathVariable UUID id, RedirectAttributes redirectAttributes){
        UserProfile removed = userProfileService.deleteProfile(id);

        if(removed != null){
            redirectAttributes.addFlashAttribute("successMessage",
                "Sucessfully delete profile with ID " + id);
        } else{
            redirectAttributes.addFlashAttribute("errorMessage",
                "Profile with ID " + id  + " not found");
        }

        return "redirect:/profile";
    }

    @GetMapping("/match")
    public String matchForm(Model model) {
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        return "profile/match";
    }

    @PostMapping("/match")
    public String calculateMatch(
            @RequestParam UUID user1Id,
            @RequestParam UUID user2Id,
            Model model
    ) {
        if (user1Id == null || user2Id == null) {
            model.addAttribute("title", "Match Error");
            model.addAttribute("message", "Both users must be selected to make a match!");
            return "error/404";
        }

        UserProfile user1 = userProfileService.getUserProfile(user1Id);
        UserProfile user2 = userProfileService.getUserProfile(user2Id);

        if (user1 == null || user2 == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "One of the users was not found!");
            return "error/404";
        }

        int score = userProfileService.getRandomMatchScore(user1Id, user2Id);
        String message = userProfileService.getMatchMessage(score);
        String imageUrl = userProfileService.getMatchImage(score);

        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("user1", user1);
        model.addAttribute("user2", user2);
        model.addAttribute("score", score);
        model.addAttribute("message", message);
        model.addAttribute("imageUrl", imageUrl);

        return "profile/match";
    }
}