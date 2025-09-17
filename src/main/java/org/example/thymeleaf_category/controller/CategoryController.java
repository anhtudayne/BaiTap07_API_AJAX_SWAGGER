package org.example.thymeleaf_category.controller;

import org.example.thymeleaf_category.entity.Category;
import org.example.thymeleaf_category.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(
            @RequestParam(value = "q", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size,
            Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categoryPage = categoryService.search(keyword, pageable);
        model.addAttribute("page", categoryPage);
        model.addAttribute("q", keyword == null ? "" : keyword);
        return "categories/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        Category category = new Category();
        category.setStatus(Category.Status.ACTIVE);
        category.setCreatedAt(LocalDateTime.now());
        model.addAttribute("category", category);
        return "categories/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("category") Category category,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }

        try {
            // Đảm bảo CreatedAt được thiết lập nếu là bản ghi mới
            if (category.getId() == null && category.getCreatedAt() == null) {
                category.setCreatedAt(LocalDateTime.now());
            }

            categoryService.save(category);
            redirectAttributes.addFlashAttribute("success",
                    category.getId() == null ? "Thêm danh mục thành công!" : "Cập nhật danh mục thành công!");
        } catch (Exception e) {
            model.addAttribute("error", "Không thể lưu danh mục: " + e.getMessage());
            return "categories/form";
        }
        return "redirect:/categories";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        try {
            Category category = categoryService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với ID: " + id));
            model.addAttribute("category", category);
            return "categories/form";
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi tìm danh mục: " + e.getMessage());
            return list(null, 0, 5, model);
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        try {
            // Kiểm tra xem danh mục có tồn tại không
            categoryService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với ID: " + id));

            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Đã xóa danh mục thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa danh mục: " + e.getMessage());
        }
        return "redirect:/categories";
    }
}
