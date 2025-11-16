package io.namiraaulia.sidating_app_be;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Profile;
// import org.springframework.boot.CommandLineRunner;

// import com.github.javafaker.Faker;
// import com.github.javafaker.Name;

// import io.namiraaulia.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
// import io.namiraaulia.sidating_app_be.model.Role;
// import io.namiraaulia.sidating_app_be.model.Post;
// import io.namiraaulia.sidating_app_be.model.UserProfile;
// import io.namiraaulia.sidating_app_be.repository.RoleRepository;
// import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
// import io.namiraaulia.sidating_app_be.repository.PostRepository;
// import io.namiraaulia.sidating_app_be.restservice.UserProfileRestService; 

// import java.util.Locale;
// import java.time.ZoneId;
// import java.util.List;
// import java.time.LocalDateTime;
// import java.util.Random;

@SpringBootApplication
@EnableJpaAuditing
public class SidatingAppBeApplication {
    public static void main(String[] args) {
        SpringApplication.run(SidatingAppBeApplication.class, args);
    }

    // @Profile("!test")
    // @Bean
    // public CommandLineRunner createDummyData(
    //         UserProfileRestService userProfileService,
    //         UserProfileRepository userProfileRepository,
    //         PostRepository postRepository,
    //         RoleRepository roleRepository 
    // ) {
    //     return args -> {
    //         Faker faker = new Faker(Locale.of("id_ID"));
    //         Random random = new Random();

    //         // --- BUAT/AMBIL ROLE DEFAULT ---
    //         System.out.println("Checking/Creating default User...");
    //         Role userRole = roleRepository.findByRoleName("User")
    //                 .orElseGet(() -> {
    //                     Role newRole = new Role();
    //                     newRole.setRoleName("User");
    //                     return roleRepository.save(newRole);
    //                 });

           
    //         String userRoleName = userRole.getRoleName(); 
    //         System.out.println("Using Role Name: " + userRoleName + " for dummy users.");


    //         System.out.println("Generating 100 dummy UserProfiles...");

    //         for (int i = 0; i < 100; i++) {
    //             Name name = faker.name();
    //             String username = name.username() + i; // unik

    //             AddUserProfileRequestDTO createUserDto = AddUserProfileRequestDTO.builder()
    //                     .username(username)
    //                     .password("password123") 
    //                     .roleName(userRoleName)
                        
    //                     .name(name.fullName())
    //                     .nickname(name.firstName())
    //                     .email(username + "@apap.id") 
    //                     .phoneNumber(faker.phoneNumber().phoneNumber())
    //                     .location(faker.address().fullAddress())
    //                     .bio(faker.witcher().quote())
    //                     .interests(List.of(faker.witcher().school(), faker.book().genre())) 
    //                     .hobbies(List.of(faker.programmingLanguage().name(), faker.food().dish()))
    //                     .gender(i % 2 == 0 ? "MALE" : "FEMALE")
    //                     .birthdate(faker.date().birthday(18, 25)
    //                             .toInstant()
    //                             .atZone(ZoneId.systemDefault())
    //                             .toLocalDate())
    //                     // .isActive(true)
    //                     .build();
                
    //             userProfileService.createUserProfile(createUserDto);
    //         }

    //         // --- GENERATE POSTS ---
    //         List<UserProfile> allUsers = userProfileRepository.findAll();

    //         System.out.println("Generating 100 dummy Posts...");
    //         for (int i = 0; i < 100; i++) {
    //             UserProfile randomUser = allUsers.get(random.nextInt(allUsers.size()));

    //             Post post = Post.builder()
    //                     // .id(UUID.randomUUID())
    //                     .userProfile(randomUser)
    //                     .userProfileId(randomUser.getId())
    //                     .imageUrl("https://picsum.photos/400/400?random=" + i)
    //                     .caption(faker.lorem().sentence())
    //                     .createdAt(LocalDateTime.now().minusDays(random.nextInt(30)))
    //                     .updatedAt(LocalDateTime.now())
    //                     // .isActive(true)
    //                     .build();

    //             postRepository.save(post);
    //         }

    //         System.out.println("Successfully generated 100 UserProfiles and 100 Posts!");
    //     };
    // }
}
