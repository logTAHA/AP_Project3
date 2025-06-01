package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Category;
import ir.ac.kntu.domain.repository.CategoryRepository;
import ir.ac.kntu.infrastructure.database.DbCategoryRepository;

import java.util.List;

public class CategoryService {
    private static final CategoryService instance = new CategoryService();

    private CategoryService() {
    }

    public static CategoryService getInstance() {
        return instance;
    }

    private final CategoryRepository categoryRep = DbCategoryRepository.getInstance();

    public List<Category> getAllCategories() throws Exception {
        return categoryRep.getAllCategories();
    }
}
