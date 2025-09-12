package io.namiraaulia.sidating_app_be.controller;

import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.model.UserProfile;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/posts")
public class PostController {
    private List<Post> postDB = new ArrayList<>();
    private final UserProfileController userProfileController;

    // ambil userProfileDB dari UserProfileController
    public PostController(UserProfileController userProfileController) {
        this.userProfileController = userProfileController;

        // cek kalau ada user di profile DB
        if (!userProfileController.getAllProfiles().isEmpty()) {
            UserProfile firstUser = userProfileController.getAllProfiles().get(0);

            postDB.add(Post.builder()
                    .id(UUID.randomUUID())
                    .userProfileId(firstUser.getId())
                    .userProfile(firstUser)
                    .imageUrl("https://cdn.antaranews.com/cache/1200x800/2022/12/27/uilomba.jpg")
                    .caption("Hello APAP! Ini post dummy pertama!")
                    .createdAt(LocalDateTime.now())
                    .build()
            );
        }
    }

    public List<Post> getAllPosts() {
        return postDB;
    }

    @GetMapping
    public String getAllPost(
        @RequestParam(required = false) UUID userId,
        @RequestParam(required = false, defaultValue = "desc") String sort,
        Model model) {

        List<Post> posts = new ArrayList<>(postDB);

        // filter by userId kalau ada
        if (userId != null) {
            posts.removeIf(post -> !post.getUserProfileId().equals(userId));
        }

        // sort by createdAt
        if ("asc".equalsIgnoreCase(sort)) {
            posts.sort(Comparator.comparing(Post::getCreatedAt)); // oldest first
        } else {
            posts.sort(Comparator.comparing(Post::getCreatedAt).reversed()); // newest first
        }

        model.addAttribute("posts", posts);
        model.addAttribute("users", userProfileController.getAllProfiles());
        model.addAttribute("sort", sort); 
        return "posts/view-all";
    }


    @GetMapping("/{id}")
    public String getPostById(@PathVariable UUID id, Model model) {
        Optional<Post> postOptional = postDB.stream()
                .filter(post -> post.getId().equals(id))
                .findFirst();

        if (postOptional.isEmpty()) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("post", postOptional.get());
        return "posts/detail";
    }


    @GetMapping("/create")
    public String formCreatePost(Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("post", new Post());
        model.addAttribute("users", userProfileController.getAllProfiles());
        return "posts/form";
    }


    @PostMapping("/create")
    public String createPost(@ModelAttribute Post post, RedirectAttributes redirectAttributes) {
        post.setId(UUID.randomUUID());
        post.setCreatedAt(LocalDateTime.now());

        // cari userProfile dari id
        userProfileController.getAllProfiles().stream()
                .filter(u -> u.getId().equals(post.getUserProfileId()))
                .findFirst()
                .ifPresent(post::setUserProfile);

        postDB.add(post);

        redirectAttributes.addFlashAttribute("successMessage",
                "Successfully create new post with ID " + post.getId());
        return "redirect:/posts";
    }


    @GetMapping("/update/{id}")
    public String formEditPost(@PathVariable UUID id, Model model) {
        Optional<Post> postOptional = postDB.stream()
                .filter(post -> post.getId().equals(id))
                .findFirst();

        if (postOptional.isEmpty()) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("isEdit", true);
        model.addAttribute("post", postOptional.get());
        model.addAttribute("users", userProfileController.getAllProfiles());
        return "posts/form";
    }

    @PutMapping("/update/{id}")
    public String updatePost(@PathVariable UUID id,
                            @ModelAttribute Post updatedPost,
                            RedirectAttributes redirectAttributes) {
        for (int i = 0; i < postDB.size(); i++) {
            if (postDB.get(i).getId().equals(id)) {
                updatedPost.setId(id);
                updatedPost.setCreatedAt(postDB.get(i).getCreatedAt());

                userProfileController.getAllProfiles().stream()
                        .filter(u -> u.getId().equals(updatedPost.getUserProfileId()))
                        .findFirst()
                        .ifPresent(updatedPost::setUserProfile);

                postDB.set(i, updatedPost);

                redirectAttributes.addFlashAttribute("successMessage",
                        "Successfully update post with ID " + id);
                break;
            }
        }

        return "redirect:/posts";
    }


    @DeleteMapping("/delete/{id}")
    public String deletePost(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        boolean removed = postDB.removeIf(post -> post.getId().equals(id));

        if (removed) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully delete post with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Post with ID " + id + " not found");
        }
        return "redirect:/posts";
    }
    


}
