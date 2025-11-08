// package io.namiraaulia.sidating_app_be.controller;

// import org.junit.jupiter.api.Disabled;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
// import org.springframework.test.web.servlet.MockMvc;
// import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
// import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

// import io.namiraaulia.sidating_app_be.service.UserProfileService;

// /**
//  * Unit tests for the HelloWorldController
//  */
// @Disabled
// @WebMvcTest(HelloWorldController.class)
// public class HelloWorldControllerTest {
    
//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private UserProfileService userProfileService;
//     @MockBean
//     private JpaMetamodelMappingContext jpaMetamodelMappingContext;

//     /**
//      * Test that the root endpoint returns the hello view
//      * with the expected model attributes
//      */
//     @Test
//     public void testHelloWorldEndpoint() throws Exception {
//         mockMvc.perform(MockMvcRequestBuilders.get("/"))
//                 .andExpect(MockMvcResultMatchers.status().isOk())
//                 .andExpect(MockMvcResultMatchers.view().name("hello"))
//                 .andExpect(MockMvcResultMatchers.model().attribute("title", "Spring Boot MVC Introduction"))
//                 .andExpect(MockMvcResultMatchers.model().attribute("message", "Hello World from Spring Boot MVC!"));
//     }

//     @Test
//     public void testHelloWithPathParam() throws Exception {
//         mockMvc.perform(MockMvcRequestBuilders.get("/Namira"))
//                 .andExpect(MockMvcResultMatchers.status().isOk())
//                 .andExpect(MockMvcResultMatchers.view().name("hello"))
//                 .andExpect(MockMvcResultMatchers.model().attribute("title", "Spring Boot MVC with Path Variable"))
//                 .andExpect(MockMvcResultMatchers.model().attribute("message", "Hello Namira! Welcome to Spring Boot MVC!"));
//     }
// }
