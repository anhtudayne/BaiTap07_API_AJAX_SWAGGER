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
    //localhost:8080/categories
}


