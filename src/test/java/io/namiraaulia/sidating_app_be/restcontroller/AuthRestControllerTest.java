package io.namiraaulia.sidating_app_be.restcontroller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.namiraaulia.sidating_app_be.model.Role;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import io.namiraaulia.sidating_app_be.restdto.request.security.LoginJwtRequestDTO;
import io.namiraaulia.sidating_app_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private UserProfileRepository userRepository;

    private UserProfile mockUser;
    private Role mockRole;

    @BeforeEach
    void setUp() {
        mockRole = new Role();
        mockRole.setRoleName("USER");

        mockUser = new UserProfile();
        mockUser.setId(UUID.randomUUID());
        mockUser.setUsername("namira");
        mockUser.setPassword("password123");
        mockUser.setEmail("namira@example.com");
        mockUser.setName("Namira Aulia");
        mockUser.setNickname("Mira");
        mockUser.setRole(mockRole);
    }

    @Test
    void testLogin_Success() throws Exception {
        // Arrange
        LoginJwtRequestDTO request = new LoginJwtRequestDTO();
        request.setUsername("namira");
        request.setPassword("password123");

        when(userRepository.findByUsername("namira")).thenReturn(mockUser);
        when(jwtUtils.generateJwtToken(
                anyString(), anyString(), anyString(), anyString(), anyString()
        )).thenReturn("mocked-jwt-token");

        // Act + Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login Berhasil"))
                .andExpect(jsonPath("$.data.username").value("namira"))
                .andExpect(jsonPath("$.data.roleName").value("USER"))
                .andExpect(jsonPath("$.data.token").value("mocked-jwt-token"));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtils).generateJwtToken(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testLogin_Failure() throws Exception {
        // Arrange
        LoginJwtRequestDTO request = new LoginJwtRequestDTO();
        request.setUsername("wronguser");
        request.setPassword("wrongpass");

        doThrow(new AuthenticationException("Bad credentials") {}).when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        // Act + Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Username atau Password salah!"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verifyNoInteractions(jwtUtils);
    }
}
