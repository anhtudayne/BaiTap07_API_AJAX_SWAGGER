package org.example.thymeleaf_category.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api-view")
public class ApiViewController {

    @GetMapping("/categories")
    public String categoriesApiView() {
        return "api/categories";
    }
}
