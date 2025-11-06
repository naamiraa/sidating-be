// package io.namiraaulia.sidating_app_be.controller;

// import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;


// /*
//  * A simple controller to demonstrate Spring Boot MVC basics
//  */
// @Controller
// public class HelloWorldController {
//     /**
//      * Handles GET requests to the root path
//      * @param model the Model to add attributes to
//      * @return the view name
//      */
//     @GetMapping({"/"})
//     public String helloWorld(Model model) {
//         model.addAttribute("message", "Hello World from Spring Boot MVC!");
//         model.addAttribute("title", "Spring Boot MVC Introduction");
//         return "hello";
//     }
    
//     /**
//      * Handles GET requests with a path variable, e.g. /Namira.
//      *
//      * @param name  value from the URL
//      * @param model the Model to add attributes to
//      * @return the "hello" view
//      */
//     @GetMapping("/{name}")
//     public String helloWithPathParam(@PathVariable("name") String name, Model model) {
//         model.addAttribute("message", "Hello " + name + "! Welcome to Spring Boot MVC!");
//         model.addAttribute("title", "Spring Boot MVC with Path Variable");
//         return "hello";
//     }
    
// }

