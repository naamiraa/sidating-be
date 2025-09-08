package io.namiraaulia.sidating_app_be.controller;

import io.namiraaulia.sidating_app_be.model.UserProfile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/profile")
public class UserProfileController { 
    private List<UserProfile> userProfileDB = new ArrayList<>();

    public UserProfileController(){
        userProfileDB.add(UserProfile.builder()
            .id(UUID.randomUUID())
            .name("Namira Aulia")
            .nickname("Namira")
            .birthdate(LocalDate.of(2006,2, 17))
            .hobbies("Cycling")
            .gender("FEMALE")
            .location("Jakarta")
            .bio("Information System Student.")
            .email("namira@example.com")
            .phoneNumber("081234567890")
            .interests("Technology, Project Management")
            .createdAt(LocalDate.now())
            .updatedAt(LocalDate.now())
            .isActive(true)
            .build()
        );

        userProfileDB.add(UserProfile.builder()
            .id(UUID.randomUUID())
            .name("Dek Depe")
            .nickname("Depe")
            .birthdate(LocalDate.of(2003, 2, 15))
            .hobbies("Traveling")
            .gender("Male")
            .location("Depok")
            .bio("Master Coder")
            .email("depe@example.com")
            .phoneNumber("089876543211")
            .interests("Traveling, Hiking")
            .createdAt(LocalDate.now())
            .updatedAt(LocalDate.now())
            .isActive(true)
            .build()
        );
    }

    public List<UserProfile> getAllProfiles() {
        return userProfileDB;
    }

    @GetMapping
    public String getAllProfile(Model model) {
        model.addAttribute("userProfiles", userProfileDB);
        return "profile/view-all";
    }

    @GetMapping("/{id}")
    public String getProfileById(@PathVariable UUID id, Model model) {
        Optional<UserProfile> userProfileOptional = userProfileDB.stream()
            .filter(user -> user.getId().equals(id))
            .findFirst();
        
        if (userProfileOptional.isEmpty()){
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("userProfile", userProfileOptional.get());
        return "profile/detail";
    }

    @GetMapping("/create")
    public String formProfile(Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("userProfile", new UserProfile());
        return "profile/form";
    }

    @PostMapping("/create")
    public String createProfile(@ModelAttribute UserProfile userProfile,
                                RedirectAttributes redirectAttributes) {
        userProfile.setId(UUID.randomUUID());
        userProfile.setCreatedAt(LocalDate.now());
        userProfile.setUpdatedAt(LocalDate.now());
        userProfileDB.add(userProfile);

        redirectAttributes.addFlashAttribute("successMessage",
                "Successfully create new profile with ID " + userProfile.getId());
        
        return "redirect:/profile";
    }

    @GetMapping("/update/{id}")
    public String formEditProfile(@PathVariable UUID id, Model model){
        Optional<UserProfile> userProfileOptional = userProfileDB.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst();

        if (userProfileOptional.isEmpty()){
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("isEdit", true);
        model.addAttribute("userProfile", userProfileOptional.get());
        model.addAttribute("profileId", id);

        return "profile/form";
    }
    
    @PutMapping("/update/{id}")
    public String updateProfile(@PathVariable UUID id, 
                                @ModelAttribute UserProfile updatedProfile,
                                RedirectAttributes redirectAttributes) {
        for (int i = 0; i < userProfileDB.size(); i++){
            if (userProfileDB.get(i).getId().equals(id)){
                updatedProfile.setId(id);
                updatedProfile.setCreatedAt(userProfileDB.get(i).getCreatedAt());
                updatedProfile.setUpdatedAt(LocalDate.now());
                userProfileDB.set(i, updatedProfile);

                redirectAttributes.addFlashAttribute("successMessage",
                    "Succesfully update profile with ID " + id);
                break;   
            }
        }
        
        return "redirect:/profile";
    }

    @DeleteMapping("/delete/{id}")
    public String deleteProfile(@PathVariable UUID id, RedirectAttributes redirectAttributes){
        boolean removed = userProfileDB.removeIf(user -> user.getId().equals(id));

        if(removed){
            redirectAttributes.addFlashAttribute("successMessage",
                "Sucessfully delete profile with ID " + id);
        } else{
            redirectAttributes.addFlashAttribute("errorMessage",
                "Profile with ID " + id  + " not found");
        }

        return "redirect:/profile";
    }
    
    

}