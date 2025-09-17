package org.example.thymeleaf_category.service;

import org.example.thymeleaf_category.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CategoryService {
    Page<Category> search(String keyword, Pageable pageable);
    Optional<Category> findById(Integer id);
    Category save(Category category);
    void deleteById(Integer id);
}


