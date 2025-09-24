package org.example.thymeleaf_category.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    // redirect to categories

    @GetMapping("/")
    public String home() {
        return "redirect:/categories";
    }
    
    // Alternative route to API view
    @GetMapping("/api")
    public String apiHome() {
        return "redirect:/api-view/categories";
    }
    //localhost:8080/categories - Thymeleaf view
    //localhost:8080/api-view/categories - API view with AJAX
}


