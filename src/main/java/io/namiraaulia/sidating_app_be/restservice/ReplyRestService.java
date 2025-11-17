package io.namiraaulia.sidating_app_be.restservice;
 
import io.namiraaulia.sidating_app_be.model.Reply;
import io.namiraaulia.sidating_app_be.repository.ReplyRepository;
import io.namiraaulia.sidating_app_be.restdto.external.PostDTO;
import io.namiraaulia.sidating_app_be.restdto.request.reply.CreateReplyRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.reply.UpdateReplyRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.reply.ReplyResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import io.namiraaulia.sidating_app_be.security.jwt.JwtUtils; 
import org.springframework.security.core.Authentication;
import java.time.LocalDateTime;


import org.springframework.security.core.GrantedAuthority;
import java.util.Collection;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
 
@Service
public class ReplyRestService {
 
    @Autowired
    private ReplyRepository replyRepository;
 
    @Autowired
    private ExternalApiService externalApiService;

    @Autowired
    private JwtUtils jwtUtils;
 
    public List<ReplyResponseDTO> getAllReplies() {
        List<Reply> replies = replyRepository.findAll();
        return replies.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
 
    public List<ReplyResponseDTO> getRepliesByPostId(UUID postId) {
        List<Reply> replies = replyRepository.findByPostIdOrderByCreatedAtDesc(postId);
        return replies.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
 
    public ReplyResponseDTO getReplyById(UUID id) {
        Reply reply = replyRepository.findById(id).orElse(null);
        if (reply == null) {
            return null;
        }
        return mapToResponseDTO(reply);
    }

    // public ReplyResponseDTO createReply(CreateReplyRequestDTO requestDTO) {
    //     UUID authenticatedUserId = getAuthenticatedUserId();

    //     HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    //     String token = request.getHeader("Authorization").substring(7); // Hapus "Bearer "

    //     String authenticatedUsername = jwtUtils.getUserNameFromJwtToken(token);
    //     String authenticatedName = jwtUtils.getNameFromJwtToken(token); // Pastikan JwtUtils punya ini

    //     PostDTO post = externalApiService.getPost(requestDTO.getPostId());
    //     if (post == null) {
    //         throw new RuntimeException("Post with id " + requestDTO.getPostId() + " not found");
    //     }

    //     Reply reply = Reply.builder()
    //             .postId(requestDTO.getPostId())
    //             .userProfileId(authenticatedUserId)      
    //             .content(requestDTO.getContent())
    //             .userProfileName(authenticatedName)   
    //             .userProfileUsername(authenticatedUsername) 
    //             .build();

    //     // 5. Simpan dan kembalikan response
    //     Reply savedReply = replyRepository.save(reply);
    //     return mapToResponseDTO(savedReply);
    // }


    public ReplyResponseDTO createReply(CreateReplyRequestDTO requestDTO) {
        UUID authenticatedUserId = getAuthenticatedUserId();

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String token = request.getHeader("Authorization");

        String authenticatedUsername = "Unknown";
        String authenticatedName = "Unknown";

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            authenticatedUsername = jwtUtils.getUserNameFromJwtToken(token);
            
            try {
                String nameInToken = jwtUtils.getNameFromJwtToken(token);
                if (nameInToken != null) {
                    authenticatedName = nameInToken;
                } else {
                    authenticatedName = authenticatedUsername;
                }
            } catch (Exception e) {
                authenticatedName = authenticatedUsername; // Fallback
            }
        }

        PostDTO post = externalApiService.getPost(requestDTO.getPostId());
        if (post == null) {
            throw new RuntimeException("Post with id " + requestDTO.getPostId() + " not found");
        }

        Reply reply = Reply.builder()
                .postId(requestDTO.getPostId())
                .userProfileId(authenticatedUserId)      
                .content(requestDTO.getContent())
                .userProfileName(authenticatedName)   
                .userProfileUsername(authenticatedUsername) 
                .build();

        Reply savedReply = replyRepository.save(reply);
        return mapToResponseDTO(savedReply);
    }


    private UUID getAuthenticatedUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null) {
            Object details = authentication.getDetails();
            System.out.println(">>> DEBUG AUTH CHECK:");
            System.out.println(">>> Principal: " + authentication.getPrincipal());
            System.out.println(">>> Details Class: " + (details != null ? details.getClass().getName() : "NULL"));
            System.out.println(">>> Details Value: " + details);
        } else {
            System.out.println(">>> DEBUG AUTH CHECK: Authentication object is NULL");
        }

        // Cek apakah ID ada di 'details' sebagai UUID 
        if (authentication != null && authentication.getDetails() instanceof UUID) {
            return (UUID) authentication.getDetails();
        }

        // Cek apakah ID ada di 'details' tapi berbentuk String 
        if (authentication != null && authentication.getDetails() instanceof String) {
            try {
                return UUID.fromString((String) authentication.getDetails());
            } catch (Exception e) {
                System.out.println(">>> Plan 2 Gagal: Details bukan UUID string valid.");
            }
        }

        // Ambil dari Token di Header (Jika Filter gagal inject)
        try {
             HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
             String token = request.getHeader("Authorization");
             
             if (token != null && token.startsWith("Bearer ")) {
                 String cleanToken = token.substring(7);
                 // Ambil ID langsung dari token string
                 String idFromToken = jwtUtils.getIdFromJwtToken(cleanToken);
                 System.out.println(">>> PLAN 3 SUCCESS: Mengambil ID langsung dari token header: " + idFromToken);
                 return UUID.fromString(idFromToken);
             }
        } catch (Exception e) {
            System.out.println(">>> PLAN 3 ERROR: " + e.getMessage());
        }

        throw new SecurityException("User not authenticated or User ID not found in token details.");
    }


    public ReplyResponseDTO updateReply(UUID replyId, UpdateReplyRequestDTO requestDTO) {
        UUID currentUserId = getAuthenticatedUserId();
        
        Reply reply = replyRepository.findById(replyId)
                .orElseThrow(() -> new EntityNotFoundException("Reply not found with id: " + replyId));

        boolean isOwner = reply.getUserProfileId().equals(currentUserId);
        boolean isAdmin = hasRole("Admin"); 

        if (!isOwner && !isAdmin) {
            throw new SecurityException("You are not authorized to edit this reply.");
        }

        reply.setContent(requestDTO.getContent());
        reply.setUpdatedAt(LocalDateTime.now()); 
        
        Reply updatedReply = replyRepository.save(reply);
        
        return mapToResponseDTO(updatedReply);
    }


    public void deleteReply(UUID replyId) {
        UUID currentUserId = getAuthenticatedUserId();
        
        Reply reply = replyRepository.findById(replyId)
                .orElseThrow(() -> new EntityNotFoundException("Reply not found with id: " + replyId));

        boolean isOwner = reply.getUserProfileId().equals(currentUserId);
        boolean isAdmin = hasRole("Admin"); 

        if (!isOwner && !isAdmin) {
            throw new SecurityException("You are not authorized to delete this reply.");
        }

        replyRepository.delete(reply);
    }


    private boolean hasRole(String roleName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        for (GrantedAuthority authority : authorities) {
            if (authority.getAuthority().equalsIgnoreCase(roleName)) {
                return true;
            }
            if (authority.getAuthority().equalsIgnoreCase("ROLE_" + roleName)) {
                return true;
            }
        }
        return false;
    }



    private ReplyResponseDTO mapToResponseDTO(Reply reply) {
        // UserProfileDTO user = externalApiService.getUserProfile(reply.getUserProfileId());
        PostDTO post = externalApiService.getPost(reply.getPostId());
 
        return ReplyResponseDTO.builder()
                .id(reply.getId())
                .postId(reply.getPostId())
                .userProfileId(reply.getUserProfileId())
                .content(reply.getContent())
                .createdAt(reply.getCreatedAt())
                .updatedAt(reply.getUpdatedAt())
                // .userProfile(user)
                .userProfileName(reply.getUserProfileName())
                .userProfileUsername(reply.getUserProfileUsername())
                .post(post)
                .build();
    }
}