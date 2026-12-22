package com.ticketbooking.EventService.service;

import com.ticketbooking.EventService.dto.category.CreateCategoryDTO;
import com.ticketbooking.EventService.dto.category.UpdateCategoryDTO;
import com.ticketbooking.EventService.entity.Category;
import com.ticketbooking.EventService.mapper.CategoryMapper;
import com.ticketbooking.EventService.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category createCategory(CreateCategoryDTO categoryDTO) {
        Category category = CategoryMapper.toEntity(categoryDTO);
        try {
            categoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Conflict in data"
            );
        }
        return category;
    }

    public Page<Category> getCategoryPage(int page, int size) {
        return categoryRepository.findAll(
                PageRequest.of(page - 1, size)
        );
    }

    public Optional<Category> getCategoryById(UUID id) {
        return categoryRepository.findById(id);
    }

    public Category getCategoryByIdOrElseThrow(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));
    }

    @Transactional
    public Category updateCategory(UUID id, UpdateCategoryDTO updateCategoryDTO) {
        Category category = getCategoryByIdOrElseThrow(id);
        CategoryMapper.updateCategory(category, updateCategoryDTO);
        try {
            categoryRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CONFLICT"
            );
        }
        return category;
    }

    @Transactional
    public void deleteCategory(UUID id) {
        Category category = getCategoryByIdOrElseThrow(id);
        try {
            categoryRepository.delete(category);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CONFLICT"
            );
        }
    }
}