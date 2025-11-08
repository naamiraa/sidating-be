package io.namiraaulia.sidating_app_be.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

public class PostModelTest {

    @Test
    void testOnCreateSetsTimestamps() {
        Post post = new Post();
        post.setUserProfileId(UUID.randomUUID());
        post.setImageUrl("https://example.com/img.jpg");
        post.setCaption("Hello world");
        // post.setIsActive(true);

        // Simulasi event JPA @PrePersist
        post.onCreate();

        assertThat(post.getCreatedAt()).isNotNull();
        assertThat(post.getUpdatedAt()).isNotNull();
        assertThat(post.getCreatedAt()).isBeforeOrEqualTo(post.getUpdatedAt());
    }

    @Test
    void testOnUpdateChangesUpdatedAt() throws InterruptedException {
        Post post = new Post();
        post.onCreate(); 
        LocalDateTime firstUpdated = post.getUpdatedAt();

        // agar waktu update beda
        Thread.sleep(10);
        post.onUpdate();

        assertThat(post.getUpdatedAt()).isAfter(firstUpdated);
    }

    @Test
    void testBuilderAndFields() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Post post = Post.builder()
                .id(id)
                .userProfileId(userId)
                .imageUrl("https://example.com/img.jpg")
                .caption("Testing caption")
                .isActive(true)
                .build();

        assertThat(post.getId()).isEqualTo(id);
        assertThat(post.getUserProfileId()).isEqualTo(userId);
        assertThat(post.getImageUrl()).isEqualTo("https://example.com/img.jpg");
        assertThat(post.isActive()).isTrue();
    }
}
