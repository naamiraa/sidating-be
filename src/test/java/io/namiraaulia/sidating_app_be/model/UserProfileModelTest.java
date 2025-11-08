package io.namiraaulia.sidating_app_be.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

public class UserProfileModelTest {

    @Test
    void testOnCreateSetsTimestamps() {
        UserProfile user = new UserProfile();
        user.setUsername("namiraa");
        user.setPassword("password123");
        user.setName("Namira Aulia");
        user.setNickname("Mira");
        user.setEmail("namira@example.com");
        user.setPhoneNumber("08123456789");

        // event JPA @PrePersist
        user.onCreate();

        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
        assertThat(user.getCreatedAt()).isBeforeOrEqualTo(user.getUpdatedAt());
    }

    @Test
    void testOnUpdateChangesUpdatedAt() throws InterruptedException {
        UserProfile user = new UserProfile();
        user.onCreate();
        LocalDateTime oldUpdated = user.getUpdatedAt();

        // biar updatedAt beda waktu
        Thread.sleep(10);
        user.onUpdate();

        assertThat(user.getUpdatedAt()).isAfter(oldUpdated);
    }

    @Test
    void testBuilderSetsFieldsCorrectly() {
        UUID id = UUID.randomUUID();

        UserProfile user = UserProfile.builder()
                .id(id)
                .username("tester")
                .password("secret")
                .name("Test User")
                .nickname("TU")
                .email("test@example.com")
                .phoneNumber("0811111111")
                .isActive(true)
                .build();

        assertThat(user.getId()).isEqualTo(id);
        assertThat(user.getUsername()).isEqualTo("tester");
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.isActive()).isTrue();
    }
}
