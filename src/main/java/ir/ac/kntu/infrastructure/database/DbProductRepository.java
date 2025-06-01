package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Category;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.repository.ProductRepository;
import org.json.JSONObject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DbProductRepository implements ProductRepository {
    // Singleton Logic
    private static final DbProductRepository instance = new DbProductRepository();

    private DbProductRepository() {
    }

    public static DbProductRepository getInstance() {
        return instance;
    }

    public boolean usernameExistOrBlocked(String username) throws Exception { // 'true' if blocked or not exists
        String selectQuery = "SELECT isBlock FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(selectQuery)
        ) {
            selectSql.setString(1, username);
            ResultSet rs = selectSql.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("isBlock");
            } else return true;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public List<Product> allProducts() throws Exception {
        String selectQuery = "SELECT products.*, users.shop_name FROM products " +
                "JOIN users ON products.seller_id = users.userId";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(selectQuery)
        ) {
            ResultSet resultSet = selectSql.executeQuery();
            List<Product> products = new ArrayList<>();
            Product product;
            while (resultSet.next()) {
                // handle category because it's in another table
                int catId = resultSet.getInt("products.category_id");
                Category category;
                try {
                    category = getCategory(conn, catId);
                } catch (Exception e) {
                    continue;
                }
                JSONObject obj = new JSONObject(resultSet.getString("products.detail"));
                category.setDetail(obj);

                product = new Product();
                product.setId(resultSet.getInt("products.id"));
                product.setShopName(resultSet.getString("users.shop_name"));
                product.setSellerUsername(resultSet.getString("products.seller_username"));
                product.setName(resultSet.getString("products.name"));
                product.setDescription(resultSet.getString("products.description"));
                product.setPrice(resultSet.getInt("products.price"));
                product.setAvailable(resultSet.getBoolean("products.available"));
                product.setStock(resultSet.getInt("products.stock"));
                product.setCategory(category);
                product.setWeightFactor(resultSet.getDouble("products.weight_factor"));
                product.setTotalPurchased(resultSet.getInt("products.total_purchased"));
                product.setCreateDate(resultSet.getTimestamp("products.created_at"));
                product.setAverageRate(resultSet.getFloat("products.average_rate"));
                product.setRateCount(resultSet.getInt("products.rate_count"));
                products.add(product);
            }
            return products;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private Category getCategory(Connection conn, Integer categoryId) throws Exception {
        String selectQuery = "SELECT * FROM categories WHERE id = ?";
        PreparedStatement selectSql = conn.prepareStatement(selectQuery);
        selectSql.setInt(1, categoryId);
        ResultSet rs = selectSql.executeQuery();
        rs.next();
        Category category = new Category();
        category.setId(rs.getInt("id"));
        category.setName(rs.getString("name"));
        category.setParentId(rs.getInt("parent_id"));

        return category;
    }

    public int getCountProductInUserCart(int userId, int productId) throws Exception {
        String query = "SELECT count,user_id,product_id FROM cart WHERE user_id = ? AND product_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(query)
        ) {
            selectSql.setInt(1, userId);
            selectSql.setInt(2, productId);
            ResultSet rs = selectSql.executeQuery();
            if (rs.next()) return rs.getInt("count");
            else return 0;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public int getProductStock(int productId) throws Exception {
        String query = "SELECT stock,id FROM products WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ) {
            select.setInt(1, productId);
            ResultSet rs = select.executeQuery();
            if (rs.next()) return rs.getInt("stock");
            return 0;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public Product getProductById(int productId) throws Exception {
        String selectQuery = "SELECT products.*, users.shop_name FROM products " +
                "JOIN users ON products.seller_id = users.userId " +
                "WHERE products.id = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(selectQuery)
        ) {
            selectSql.setInt(1, productId);
            ResultSet resultSet = selectSql.executeQuery();
            if (!resultSet.next()) {
                return null;
            }
            Product product;

            int catId = resultSet.getInt("category_id");
            Category category;
            try {
                category = getCategory(conn, catId);
            } catch (Exception e) {
                return null;
            }
            JSONObject obj = new JSONObject(resultSet.getString("detail"));
            category.setDetail(obj);

            product = new Product();
            product.setId(resultSet.getInt("id"));
            product.setShopName(resultSet.getString("shop_name"));
            product.setSellerUsername(resultSet.getString("seller_username"));
            product.setName(resultSet.getString("name"));
            product.setDescription(resultSet.getString("description"));
            product.setPrice(resultSet.getInt("price"));
            product.setAvailable(resultSet.getBoolean("available"));
            product.setStock(resultSet.getInt("stock"));
            product.setCategory(category);
            product.setWeightFactor(resultSet.getDouble("weight_factor"));
            product.setTotalPurchased(resultSet.getInt("total_purchased"));
            product.setCreateDate(resultSet.getTimestamp("created_at"));
            product.setAverageRate(resultSet.getFloat("average_rate"));
            product.setRateCount(resultSet.getInt("rate_count"));

            return product;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public List<Product> allProductsInUserCart(int userId) throws Exception {
        String query =
                "SELECT products.*, users.shop_name, categories.* FROM cart " +
                        "INNER JOIN products ON cart.product_id = products.id " +
                        "INNER JOIN categories ON products.category_id = categories.id " +
                        "INNER JOIN users ON products.seller_id = users.userId " +
                        "WHERE cart.user_id = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ) {
            select.setInt(1, userId);
            try (ResultSet resultSet = select.executeQuery()) {

                List<Product> products = new ArrayList<>();
                while (resultSet.next()) {
                    Product product = getProductByResult(resultSet);

                    products.add(product);
                }
                return products;
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public Map<Product, Integer> mapProductsInUserCartWithCount(int userId) throws Exception {
        String query =
                "SELECT cart.*, products.*, users.shop_name, categories.* FROM cart " +
                        "INNER JOIN products ON cart.product_id = products.id " +
                        "INNER JOIN categories ON category_id = categories.id " +
                        "INNER JOIN users ON products.seller_id = users.userId " +
                        "WHERE cart.user_id = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ) {
            select.setInt(1, userId);
            try (ResultSet resultSet = select.executeQuery()) {
                Map<Product, Integer> products = new HashMap<>();
                while (resultSet.next()) {
                    Product product = getProductByResult(resultSet);
                    int count = resultSet.getInt("cart.count");

                    products.put(product, count);
                }
                return products;
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private Product getProductByResult(ResultSet resultSet) throws Exception {
        Product product = new Product();
        product.setId(resultSet.getInt("products.id"));
        product.setShopName(resultSet.getString("shop_name"));
        product.setSellerUsername(resultSet.getString("products.seller_username"));
        product.setName(resultSet.getString("products.name"));
        product.setDescription(resultSet.getString("products.description"));
        product.setPrice(resultSet.getInt("products.price"));
        product.setAvailable(resultSet.getBoolean("products.available"));
        product.setStock(resultSet.getInt("products.stock"));
        product.setWeightFactor(resultSet.getDouble("products.weight_factor"));
        product.setTotalPurchased(resultSet.getInt("products.total_purchased"));
        product.setCreateDate(resultSet.getTimestamp("products.created_at"));
        product.setAverageRate(resultSet.getFloat("products.average_rate"));
        product.setRateCount(resultSet.getInt("products.rate_count"));

        Category category = new Category();
        category.setId(resultSet.getInt("categories.id"));
        category.setName(resultSet.getString("categories.name"));
        category.setParentId(resultSet.getInt("categories.parent_id"));
        String detail = resultSet.getString("categories.detail");
        JSONObject obj = new JSONObject(detail != null ? detail : "{}");
        category.setDetail(obj);

        product.setCategory(category);

        return product;
    }

    @Override
    public void deleteProductFromUserCart(int productId, int userId) throws Exception {
        String query = "DELETE FROM cart WHERE product_id = ? AND user_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ) {
            select.setInt(1, productId);
            select.setInt(2, userId);
            select.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void addToUserCart(int productId, int userId) throws Exception {
        String query = "INSERT INTO cart (user_id, product_id) VALUES (?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ) {
            select.setInt(1, userId);
            select.setInt(2, productId);
            select.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void clearUserCart(int userId) throws Exception {
        String query = "DELETE FROM cart WHERE user_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setInt(1, userId);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void changeProductCountInUserCart(int productId, int userId, int count) throws Exception {
        String query = "UPDATE cart SET count = ? WHERE user_id = ? AND product_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ) {
            select.setInt(1, count);
            select.setInt(2, userId);
            select.setInt(3, productId);
            select.executeUpdate();
        }
    }

    @Override
    public void deleteProductForAllUser(int productId) throws Exception {
        String query = "DELETE FROM cart WHERE product_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ) {
            select.setInt(1, productId);
            select.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public Address getProductAddressById(int productId) throws Exception {
        String query = "SELECT * FROM address " +
                "INNER JOIN provinces ON province_id = provinces.id " +
                "INNER JOIN products ON address.id = products.address_id " +
                "WHERE products.id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setInt(1, productId);

            Address address;
            try (ResultSet resultSet = sql.executeQuery()) {
                if (!resultSet.next()) {
                    throw new Exception("Address not found");
                }
                address = DbAddressRepository.getInstance().getAddressByResult(resultSet);
            }
            return address;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}