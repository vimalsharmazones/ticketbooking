package com.ticketbooking.EventService.controller;

import com.ticketbooking.EventService.dto.category.CreateCategoryDTO;
import com.ticketbooking.EventService.dto.category.UpdateCategoryDTO;
import com.ticketbooking.EventService.entity.Category;
import com.ticketbooking.EventService.repository.CategoryRepository;
import com.ticketbooking.EventService.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/category")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<Category> createCategory(@Valid @RequestBody CreateCategoryDTO categoryDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categoryService.createCategory(categoryDTO));
    }

    @GetMapping
    public ResponseEntity<PagedModel<Category>> getCategoryPage(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(10) @Max(100) int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(categoryService.getCategoryPage(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable UUID id) {
        return ResponseEntity.of(categoryService.getCategoryById(id));
    }

    @PostMapping("/{id}")
    public ResponseEntity<Category> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryDTO categoryDTO
    ) {
        return ResponseEntity.ok(categoryService.updateCategory(id, categoryDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

}
