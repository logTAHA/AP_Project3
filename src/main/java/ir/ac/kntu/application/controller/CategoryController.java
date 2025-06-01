package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.service.CategoryService;
import ir.ac.kntu.domain.model.Category;

import java.util.List;

public class CategoryController {
    private static final CategoryController instance = new CategoryController();

    private CategoryController() {
    }

    public static CategoryController getInstance() {
        return instance;
    }

    private final CategoryService categoryService = CategoryService.getInstance();

    public List<Category> getAllCategories() throws Exception {
        try {
            return categoryService.getAllCategories();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
