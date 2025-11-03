// package io.namiraaulia.sidating_app_be;

// import org.springframework.boot.SpringApplication;
// import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.context.annotation.Bean;
// import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
// import org.springframework.boot.CommandLineRunner;

// import com.github.javafaker.Faker;
// import com.github.javafaker.Name;
// import java.util.Locale;
// import java.time.ZoneId;

// import io.namiraaulia.sidating_app_be.dto.user.CreateUserDto;
// import io.namiraaulia.sidating_app_be.service.UserProfileService;

// @SpringBootApplication
// @EnableJpaAuditing
// public class SidatingAppBeApplication {
//     public static void main(String[] args) {
//         SpringApplication.run(SidatingAppBeApplication.class, args);
//     }

//     @Bean
//     public CommandLineRunner createDummyData(UserProfileService userProfileService) {
//         return args -> {
//             System.out.println("Generating dummy user profiles...");
//             Faker faker = new Faker(Locale.of("id_ID"));

//             for (int i = 0; i < 10; i++) {
//                 Name name = faker.name();
//                 CreateUserDto createUserDto = CreateUserDto.builder()
//                         .name(name.fullName())
//                         .nickname(name.firstName())
//                         .email(name.username() + "@apap.id")
//                         .phoneNumber(faker.phoneNumber().phoneNumber())
//                         .location(faker.address().fullAddress())
//                         .bio(faker.witcher().quote())
//                         .interests(faker.witcher().school())
//                         .gender(i % 2 == 0 ? "MALE" : "FEMALE")
//                         .birthdate(faker.date().birthday(18, 25)
//                                 .toInstant()
//                                 .atZone(ZoneId.systemDefault())
//                                 .toLocalDate())
//                         .build();

//                 userProfileService.createUserProfile(createUserDto);
//             }
//             System.out.println("Dummy data generation complete.");
//         };
//     }
// }

package io.namiraaulia.sidating_app_be;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.boot.CommandLineRunner;

import com.github.javafaker.Faker;
import com.github.javafaker.Name;

import io.namiraaulia.sidating_app_be.dto.user.CreateUserDto;
import io.namiraaulia.sidating_app_be.model.Post;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import io.namiraaulia.sidating_app_be.repository.PostRepository;
import io.namiraaulia.sidating_app_be.service.UserProfileService;

import java.util.Locale;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;
import java.util.Random;

@SpringBootApplication
@EnableJpaAuditing
public class SidatingAppBeApplication {
    public static void main(String[] args) {
        SpringApplication.run(SidatingAppBeApplication.class, args);
    }

    @Bean
    public CommandLineRunner createDummyData(UserProfileService userProfileService,
                                             UserProfileRepository userProfileRepository,
                                             PostRepository postRepository) {
        return args -> {
            Faker faker = new Faker(Locale.of("id_ID"));
            Random random = new Random();

            System.out.println("Generating 100 dummy UserProfiles...");

            // Generate 100 UserProfiles
            for (int i = 0; i < 100; i++) {
                Name name = faker.name();
                CreateUserDto createUserDto = CreateUserDto.builder()
                        .name(name.fullName())
                        .nickname(name.firstName())
                        .email(name.username() + "@apap.id")
                        .phoneNumber(faker.phoneNumber().phoneNumber())
                        .location(faker.address().fullAddress())
                        .bio(faker.witcher().quote())
                        .interests(faker.witcher().school())
                        .gender(i % 2 == 0 ? "MALE" : "FEMALE")
                        .birthdate(faker.date().birthday(18, 25)
                                .toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate())
                        .build();
                userProfileService.createUserProfile(createUserDto);
            }

            List<UserProfile> allUsers = userProfileRepository.findAll();

            System.out.println("Generating 100 dummy Posts...");
            for (int i = 0; i < 100; i++) {
                UserProfile randomUser = allUsers.get(random.nextInt(allUsers.size()));

                Post post = Post.builder()
                        .id(UUID.randomUUID())
                        .userProfile(randomUser)
                        .userProfileId(randomUser.getId())
                        .imageUrl(faker.internet().avatar())
                        .caption(faker.lorem().sentence())
                        .createdAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                        .updatedAt(LocalDateTime.now())
                        .isActive(true)
                        .build();

                postRepository.save(post);
            }

            System.out.println("Successfully generated 100 UserProfiles and 100 Posts!");
        };
    }
}
