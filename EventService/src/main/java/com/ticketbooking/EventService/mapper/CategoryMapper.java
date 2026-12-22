package com.ticketbooking.EventService.mapper;

import com.ticketbooking.EventService.dto.category.CreateCategoryDTO;
import com.ticketbooking.EventService.dto.category.UpdateCategoryDTO;
import com.ticketbooking.EventService.entity.Category;

public class CategoryMapper {
    public static Category toEntity(CreateCategoryDTO categoryDTO) {
        return new Category(categoryDTO.name());
    }

    public static void updateCategory(Category category, UpdateCategoryDTO categoryDTO) {
        category.updateCategory(categoryDTO.name());
    }
}
