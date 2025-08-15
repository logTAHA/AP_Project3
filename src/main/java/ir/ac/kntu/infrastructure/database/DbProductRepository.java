package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Category;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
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

    private DbProductRepository() {}

    public static DbProductRepository getInstance() {
        return instance;
    }

    @Override
    public boolean usernameExistOrBlocked(String username) throws Exception { // 'true' if blocked or not exists
        String selectQuery = "SELECT isBlock FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(selectQuery)
        ) {
            selectSql.setString(1, username);
            try (ResultSet resultSet = selectSql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBoolean("isBlock");
                } else {
                    return true;
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public List<Product> allProducts() throws Exception {
        String query = "SELECT products.*, users.shop_name, categories.* " +
                "FROM products " +
                "INNER JOIN categories ON products.category_id = categories.id " +
                "INNER JOIN users ON products.seller_id = users.userId";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(query)
        ) {
            try (ResultSet resultSet = selectSql.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (resultSet.next()) {
                    products.add(getProductByResult(resultSet, conn));
                }
                return products;
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public List<Product> allSellerProducts(int sellerId) throws Exception {
        String query = "SELECT * FROM products " +
                "INNER JOIN categories ON products.category_id = categories.id " +
                "INNER JOIN users ON products.seller_id = users.userId " +
                "WHERE products.seller_id = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(query)
        ) {
            selectSql.setInt(1, sellerId);
            try (ResultSet resultSet = selectSql.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (resultSet.next()) {
                    products.add(getProductByResult(resultSet, conn));
                }
                return products;
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public int getCountProductInUserCart(int userId, int productId) throws Exception {
        String query = "SELECT count,user_id,product_id FROM cart WHERE user_id = ? AND product_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(query)
        ) {
            selectSql.setInt(1, userId);
            selectSql.setInt(2, productId);
            try (ResultSet resultSet = selectSql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("count");
                } else {
                    return 0;
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public int getProductStock(int productId) throws Exception {
        String query = "SELECT stock,id FROM products WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ) {
            select.setInt(1, productId);
            try (ResultSet resultSet = select.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("stock");
                }
                return 0;
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public Product getProductById(int productId) throws Exception {
        String selectQuery = "SELECT products.*, users.shop_name, categories.* " +
                "FROM products " +
                "INNER JOIN categories ON products.category_id = categories.id " +
                "INNER JOIN users ON products.seller_id = users.userId " +
                "WHERE products.id = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement selectSql = conn.prepareStatement(selectQuery)
        ) {
            selectSql.setInt(1, productId);
            try (ResultSet resultSet = selectSql.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return getProductByResult(resultSet, conn);
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public List<Product> allProductsInUserCart(int userId) throws Exception {
        String query = "SELECT products.*, users.shop_name, categories.* FROM cart " +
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
                    Product product = getProductByResult(resultSet, conn);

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
                    Product product = getProductByResult(resultSet, conn);
                    int count = resultSet.getInt("cart.count");

                    products.put(product, count);
                }
                return products;
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private void setBasicInfoProductByResultSet(Product product, ResultSet resultSet) throws Exception {
        product.setShopName(resultSet.getString("shop_name"));
        product.setSellerUsername(resultSet.getString("products.seller_username"));
        product.setName(resultSet.getString("products.name"));
        product.setDescription(resultSet.getString("products.description"));
    }

    private Product getProductByResult(ResultSet resultSet, Connection conn) throws Exception {
        Product product = new Product();
        product.setId(resultSet.getInt("products.id"));

        setBasicInfoProductByResultSet(product, resultSet);

        product.setPrice(resultSet.getLong("products.price"));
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
        String detail = resultSet.getString("products.detail");
        JSONObject obj = new JSONObject(detail != null ? detail : "{}");
        category.setDetail(obj);

        product.setCategory(category);

        product.setComments(getProductComments(product.getId(), conn));

        return product;
    }

    private List<String> getProductComments(int productId, Connection conn) throws Exception {
        String query = "SELECT user_comment FROM order_items WHERE product_id = ? AND user_comment IS NOT NULL";
        try (
                PreparedStatement select = conn.prepareStatement(query)
                ){
            select.setInt(1, productId);
            try (ResultSet resultSet = select.executeQuery()) {
                List<String> comments = new ArrayList<>();
                while (resultSet.next()) {
                    comments.add(resultSet.getString("user_comment"));
                }
                return comments;
            }
        }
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
    public Address getProductAddressById(int productId) throws Exception {
        String query = "SELECT * FROM address " +
                "INNER JOIN provinces ON address.province_id = provinces.id " +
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

    @Override
    public void changeProductPrice(int sellerId, int productId, long price) throws Exception {
        String query = "UPDATE products SET price = ? WHERE seller_id = ? AND id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement update = conn.prepareStatement(query)
        ){
            update.setLong(1, price);
            update.setInt(2, sellerId);
            update.setInt(3, productId);
            update.executeUpdate();
        }
    }

    @Override
    public void changeProductQuantity(int sellerId, int productId, int quantity) throws Exception {
        String query = "UPDATE products SET stock = ? WHERE seller_id = ? AND id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement update = conn.prepareStatement(query)
        ){
            update.setLong(1, quantity);
            update.setInt(2, sellerId);
            update.setInt(3, productId);
            update.executeUpdate();
        }

        if (quantity > 0) {
            notifUsersProductAvailable(productId);
        }
    }

    private void notifUsersProductAvailable(int productId) throws Exception {
        String productName = getProductById(productId).getName();


        String query = "SELECT * FROM notif_product_available WHERE product_id = ?";
        String notifQuery = "INSERT INTO notifications (user_id, title, message, type, object_id) VALUES (?, ?, ?, ?, ?)";
        String deleteQuery = "DELETE FROM notif_product_available WHERE product_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query);
                PreparedStatement notif = conn.prepareStatement(notifQuery);
                PreparedStatement delete = conn.prepareStatement(deleteQuery)
        ){
            select.setInt(1, productId);
            try (ResultSet resultSet = select.executeQuery()) {
                while (resultSet.next()) {
                    notif.setInt(1, resultSet.getInt("user_id"));
                    notif.setString(2, "Product \"" + productName + "\" now is available");
                    notif.setString(3, "Product " + productId + " is available\nnow you can check product and buy");
                    notif.setString(4, "product_available");
                    notif.setInt(5, productId);
                    notif.addBatch();
                }
                notif.executeBatch();
            }
            delete.setInt(1, productId);
            delete.executeUpdate();
        }
    }

    @Override
    public void addProduct(ProductDtoUser product, int sellerId) throws Exception {
        String query = "INSERT INTO products (seller_username, seller_id, address_id, name, description, detail, price, stock, category_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement insert = conn.prepareStatement(query)
        ) {
            insert.setString(1, product.getSellerUsername());
            insert.setInt(2, sellerId);
            insert.setInt(3, product.getAddressId());
            insert.setString(4, product.getName());
            insert.setString(5, product.getDescription());
            insert.setString(6, product.getCategory().getDetail().toString());
            insert.setLong(7, product.getPrice());
            insert.setInt(8, product.getStock());
            insert.setInt(9, product.getCategory().getId());
            insert.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void notifMeWhenProductAvailable(int userId, int productId) throws Exception {
        String query = "INSERT INTO notif_product_available (user_id, product_id) VALUES (?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement insert = conn.prepareStatement(query)
        ){
            insert.setInt(1, userId);
            insert.setInt(2, productId);
            insert.executeUpdate();
        }
    }

    @Override
    public boolean userSetNotifForProduct(int userId, int productId) throws Exception {
        String query = "SELECT * FROM notif_product_available WHERE user_id = ? AND product_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query)
        ){
            select.setInt(1, userId);
            select.setInt(2, productId);
            try (ResultSet resultSet = select.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    @Override
    public void removeNotifForProduct(int userId, int productId) throws Exception {
        String query = "DELETE FROM notif_product_available WHERE user_id = ? AND product_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement delete = conn.prepareStatement(query)
        ){
            delete.setInt(1, userId);
            delete.setInt(2, productId);
            delete.executeUpdate();
        }
    }
}