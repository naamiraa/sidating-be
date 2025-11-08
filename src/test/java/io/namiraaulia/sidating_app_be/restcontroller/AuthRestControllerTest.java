// package io.namiraaulia.sidating_app_be.restcontroller;

// import io.namiraaulia.sidating_app_be.model.UserProfile;
// import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
// import io.namiraaulia.sidating_app_be.restdto.request.security.LoginJwtRequestDTO;
// import io.namiraaulia.sidating_app_be.security.jwt.JwtTokenFilter;
// import io.namiraaulia.sidating_app_be.security.jwt.JwtUtils;
// import org.junit.jupiter.api.Test;
// import org.mockito.Mockito;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.context.annotation.ComponentScan;
// import org.springframework.context.annotation.FilterType;
// import org.springframework.security.authentication.AuthenticationManager;
// import org.springframework.security.core.AuthenticationException;
// import org.springframework.test.web.servlet.MockMvc;

// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// import java.util.UUID;

// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.when;

// @WebMvcTest(
//     controllers = AuthRestController.class,
//     excludeFilters = {
//         @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = { JwtTokenFilter.class })
//     }
// )
// @AutoConfigureMockMvc(addFilters = false)
// class AuthRestControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private JwtUtils jwtUtils;

//     @MockBean
//     private AuthenticationManager authenticationManager;

//     @MockBean
//     private UserProfileRepository userRepository;

//     @Test
//     void testLoginSuccess() throws Exception {
//         // Mock dependencies
//         UserProfile user = new UserProfile();
//         user.setId(UUID.randomUUID());
//         user.setUsername("testuser");
//         user.setEmail("test@example.com");
//         user.setName("Test User");
//         user.setNickname("Tester");

//         when(userRepository.findByUsername("testuser")).thenReturn(user);
//         when(jwtUtils.generateJwtToken(any(), any(), any(), any(), any())).thenReturn("fake-jwt-token");

//         String requestBody = """
//             {
//                 "username": "testuser",
//                 "password": "password123"
//             }
//         """;

//         mockMvc.perform(post("/api/auth/login")
//                 .contentType("application/json")
//                 .content(requestBody))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.message").value("Login Berhasil"))
//                 .andExpect(jsonPath("$.data.token").value("fake-jwt-token"));
//     }

//     @Test
//     void testLoginFailed() throws Exception {
//         // Mock AuthenticationManager supaya lempar error
//         Mockito.doThrow(AuthenticationException.class)
//                 .when(authenticationManager)
//                 .authenticate(any());

//         String requestBody = """
//             {
//                 "username": "wronguser",
//                 "password": "wrongpass"
//             }
//         """;

//         mockMvc.perform(post("/api/auth/login")
//                 .contentType("application/json")
//                 .content(requestBody))
//                 .andExpect(status().isUnauthorized())
//                 .andExpect(jsonPath("$.message").value("Username atau Password salah!"));
//     }
// }
