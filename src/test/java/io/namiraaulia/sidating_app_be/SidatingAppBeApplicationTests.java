// // package io.namiraaulia.sidating_app_be;

// // import org.junit.jupiter.api.Test;
// // import org.springframework.boot.CommandLineRunner;
// // import org.springframework.boot.test.context.SpringBootTest;
// // import org.springframework.boot.test.mock.mockito.MockBean;

// // @SpringBootTest
// // class SidatingAppBeApplicationTests {

// // 	// @MockBean
// // 	// private CommandLineRunner commandLineRunner;

// // 	@Test
// // 	void contextLoads() {
// // 	}

// // }



// package io.namiraaulia.sidating_app_be;

// import io.namiraaulia.sidating_app_be.repository.RoleRepository;
// import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
// import io.namiraaulia.sidating_app_be.repository.PostRepository;
// import io.namiraaulia.sidating_app_be.restservice.UserProfileRestService;

// import org.junit.jupiter.api.Test;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.test.context.ActiveProfiles;

// @SpringBootTest
// @ActiveProfiles("test")
// class SidatingAppBeApplicationTests {

//     @MockBean
//     private UserProfileRestService userProfileService;

//     @MockBean
//     private UserProfileRepository userProfileRepository;

//     @MockBean
//     private PostRepository postRepository;

//     @MockBean
//     private RoleRepository roleRepository;

//     @Test
//     void contextLoads() {
//         // Hanya untuk load Spring context
//     }
// }
