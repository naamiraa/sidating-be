package io.namiraaulia.sidating_app_be.restservice;
 
import io.namiraaulia.sidating_app_be.restdto.external.BaseResponseDTO;
import io.namiraaulia.sidating_app_be.restdto.external.PostDTO;
import io.namiraaulia.sidating_app_be.restdto.external.UserProfileDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.UUID;
import java.util.Collections;

 
@Service
public class ExternalApiService {
 
    @Autowired
    private RestTemplate restTemplate;
 
    @Value("${external.sidating-app-be-url}")
    private String be1Url;
 
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
 
        // Get token from current HTTP request
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                headers.set("Authorization", authHeader);
            }
        }
 
        return headers;
    }
 
    public UserProfileDTO getUserProfile(UUID userId) {
        try {
            String url = be1Url + "/api/profile/" + userId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());
 
            ResponseEntity<BaseResponseDTO<UserProfileDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<UserProfileDTO>>() {}
            );
 
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
 
            System.err.println("User profile response body is null for userId: " + userId);
            return null;
        } catch (Exception e) {
            System.err.println("Error fetching user profile from BE1 for userId " + userId + ": " + e.getMessage());
            return null;
        }
    }
 
    public PostDTO getPost(UUID postId) {
        try {
            String url = be1Url + "/api/posts/" + postId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());
 
            ResponseEntity<BaseResponseDTO<PostDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<PostDTO>>() {}
            );
 
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
 
            return null;
        } catch (Exception e) {
            System.err.println("Error fetching post from BE1: " + e.getMessage());
            return null;
        }
    }

   public UserProfileDTO getUserProfileByUsername(String username) {
        try {
            List<UserProfileDTO> users = searchUserProfilesByName(username);
            
            if (users == null || users.isEmpty()) {
                return null;
            }
            
            // Filter untuk mencari yang username-nya exact match
            return users.stream()
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst()
                    .orElse(null);
                    
        } catch (Exception e) {
            System.err.println("Error fetching user profile from BE1 by username " + username + ": " + e.getMessage());
            return null;
        }
    }

    public List<UserProfileDTO> searchUserProfilesByName(String name) {
        try {
            String url = be1Url + "/api/profile?search=" + name; 
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<List<UserProfileDTO>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<List<UserProfileDTO>>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return Collections.emptyList();
        } catch (Exception e) {
            System.err.println("Error searching user profile from BE1 by name " + name + ": " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
 