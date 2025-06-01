package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Category;

import java.util.List;

public interface CategoryRepository {
    List<Category> getAllCategories() throws Exception;
}
