package io.namiraaulia.sidating_app_be.repository;
 
import io.namiraaulia.sidating_app_be.model.Reply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
 
import java.util.List;
import java.util.UUID;
 
@Repository
public interface ReplyRepository extends JpaRepository<Reply, UUID> {
    List<Reply> findByPostId(UUID postId);
    List<Reply> findByUserProfileId(UUID userProfileId);
    List<Reply> findByPostIdOrderByCreatedAtDesc(UUID postId);
}