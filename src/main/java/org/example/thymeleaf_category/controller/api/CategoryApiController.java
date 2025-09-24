package org.example.thymeleaf_category.controller.api;

import org.example.thymeleaf_category.entity.Category;
import org.example.thymeleaf_category.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryApiController {

    private final CategoryService categoryService;

    public CategoryApiController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Lấy danh sách categories với tìm kiếm và phân trang
     * GET /api/categories?q=keyword&page=0&size=5
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCategories(
            @RequestParam(value = "q", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Category> categoryPage = categoryService.search(keyword, pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Lấy danh sách categories thành công");
            response.put("data", Map.of(
                    "categories", categoryPage.getContent(),
                    "pagination", Map.of(
                            "currentPage", categoryPage.getNumber(),
                            "totalItems", categoryPage.getTotalElements(),
                            "totalPages", categoryPage.getTotalPages(),
                            "hasNext", categoryPage.hasNext(),
                            "hasPrevious", categoryPage.hasPrevious(),
                            "pageSize", categoryPage.getSize()),
                    "keyword", keyword != null ? keyword : ""));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Lỗi khi lấy danh sách categories: " + e.getMessage());
            errorResponse.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Lấy thông tin category theo ID
     * GET /api/categories/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCategoryById(@PathVariable Integer id) {
        try {
            Optional<Category> categoryOpt = categoryService.findById(id);

            Map<String, Object> response = new HashMap<>();
            if (categoryOpt.isPresent()) {
                response.put("success", true);
                response.put("message", "Lấy thông tin category thành công");
                response.put("data", categoryOpt.get());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Không tìm thấy category với ID: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Lỗi khi lấy thông tin category: " + e.getMessage());
            errorResponse.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Tạo mới category
     * POST /api/categories
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createCategory(@Valid @RequestBody Category category,
            BindingResult bindingResult) {
        Map<String, Object> response = new HashMap<>();

        // Kiểm tra validation errors
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.toList());

            response.put("success", false);
            response.put("message", "Dữ liệu không hợp lệ");
            response.put("errors", errors);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            // Đảm bảo ID = null để tạo mới
            category.setId(null);

            // Thiết lập thời gian tạo nếu chưa có
            if (category.getCreatedAt() == null) {
                category.setCreatedAt(LocalDateTime.now());
            }

            // Thiết lập status mặc định nếu chưa có
            if (category.getStatus() == null) {
                category.setStatus(Category.Status.ACTIVE);
            }

            Category savedCategory = categoryService.save(category);

            response.put("success", true);
            response.put("message", "Tạo category thành công");
            response.put("data", savedCategory);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi khi tạo category: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Cập nhật category
     * PUT /api/categories/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateCategory(
            @PathVariable Integer id,
            @Valid @RequestBody Category category,
            BindingResult bindingResult) {

        Map<String, Object> response = new HashMap<>();

        // Kiểm tra validation errors
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.toList());

            response.put("success", false);
            response.put("message", "Dữ liệu không hợp lệ");
            response.put("errors", errors);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            // Kiểm tra category có tồn tại không
            Optional<Category> existingCategoryOpt = categoryService.findById(id);
            if (!existingCategoryOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Không tìm thấy category với ID: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            Category existingCategory = existingCategoryOpt.get();

            // Đảm bảo ID và createdAt không bị thay đổi
            category.setId(id);
            category.setCreatedAt(existingCategory.getCreatedAt());

            Category updatedCategory = categoryService.save(category);

            response.put("success", true);
            response.put("message", "Cập nhật category thành công");
            response.put("data", updatedCategory);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi khi cập nhật category: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Xóa category
     * DELETE /api/categories/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Kiểm tra category có tồn tại không
            Optional<Category> categoryOpt = categoryService.findById(id);
            if (!categoryOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Không tìm thấy category với ID: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            categoryService.deleteById(id);

            response.put("success", true);
            response.put("message", "Xóa category thành công");
            response.put("data", Map.of("deletedId", id));
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi khi xóa category: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Lấy tất cả categories không phân trang (cho dropdown, select...)
     * GET /api/categories/all
     */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllCategoriesNoPaging() {
        try {
            // Lấy tất cả với page size lớn
            Pageable pageable = PageRequest.of(0, 1000);
            Page<Category> categoryPage = categoryService.search(null, pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Lấy tất cả categories thành công");
            response.put("data", Map.of(
                    "categories", categoryPage.getContent(),
                    "total", categoryPage.getTotalElements()));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Lỗi khi lấy danh sách categories: " + e.getMessage());
            errorResponse.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}