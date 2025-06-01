package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Category;
import ir.ac.kntu.domain.repository.CategoryRepository;
import org.json.JSONObject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DbCategoryRepository implements CategoryRepository {
    private static final DbCategoryRepository instance = new DbCategoryRepository();

    private DbCategoryRepository() {
    }

    public static DbCategoryRepository getInstance() {
        return instance;
    }

    @Override
    public List<Category> getAllCategories() throws Exception { // 'true' if blocked or not exists
        String selectQuery = "SELECT * FROM categories";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(selectQuery);
                ResultSet resultSet = selectSql.executeQuery()
        ) {
            List<Category> categories = new ArrayList<>();
            while (resultSet.next()) {
                Category category = new Category();
                category.setId(resultSet.getInt("id"));
                category.setName(resultSet.getString("name"));
                category.setParentId(resultSet.getInt("parent_id"));
                String temp = resultSet.getString("detail");
                JSONObject obj = (temp == null) ? new JSONObject("{}") : new JSONObject(temp);
                category.setDetail(obj);
                categories.add(category);
            }
            return categories;
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}