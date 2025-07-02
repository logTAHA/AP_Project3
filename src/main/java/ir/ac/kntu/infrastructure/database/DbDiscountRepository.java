package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Discount;
import ir.ac.kntu.domain.repository.DiscountRepository;
import ir.ac.kntu.util.Calendar;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class DbDiscountRepository implements DiscountRepository {
    private final static DbDiscountRepository instance = new DbDiscountRepository();
    private DbDiscountRepository() {}
    public static DbDiscountRepository getInstance() {
        return instance;
    }

    @Override
    public List<Discount> getUserDiscounts(int userId) throws Exception{
        String query = "SELECT * FROM discount WHERE user_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
        ){
            stmt.setInt(1, userId);
            try (ResultSet result = stmt.executeQuery()) {
                List<Discount> discounts = new ArrayList<>();
                while (result.next()) {
                    discounts.add(getDiscountFromResultSet(result));
                }
                return discounts;
            }

        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public Discount getDiscountById(int discountId) throws Exception {
        String query = "SELECT * FROM discount WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
        ){
            stmt.setInt(1, discountId);
            try (ResultSet result = stmt.executeQuery()) {
                if (result.next()) {
                    return getDiscountFromResultSet(result);
                } else {
                    throw new Exception("Discount not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public Discount getDiscountById(Connection conn, int discountId) throws Exception {
        String query = "SELECT * FROM discount WHERE id = ?";
        try (
                PreparedStatement stmt = conn.prepareStatement(query);
        ){
            stmt.setInt(1, discountId);
            try (ResultSet result = stmt.executeQuery()) {
                if (result.next()) {
                    return getDiscountFromResultSet(result);
                } else if (discountId > 0) {
                    throw new Exception("Discount not found");
                }
                return new Discount();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private Discount getDiscountFromResultSet(ResultSet result) throws Exception {
        Discount discount = new Discount();
        discount.setId(result.getInt("id"));
        discount.setCode(result.getString("code"));
        discount.setUserId(result.getInt("user_id"));
        discount.setDescription(result.getString("description"));
        discount.setDiscountType(result.getString("discount_type"));
        discount.setDiscountValue(result.getDouble("discount_value"));
        discount.setMinOrderAmount(result.getDouble("min_order_amount"));
        discount.setMaxOrderAmount(result.getDouble("max_order_amount"));
        discount.setMaxUses(result.getInt("max_uses"));
        discount.setUsedCount(result.getInt("used_count"));
        discount.setCreatedAt(result.getTimestamp("created_at"));
        discount.setExpiredAt(result.getTimestamp("expired_at"));

        LocalDateTime now = LocalDateTime.ofInstant(Calendar.now(), ZoneId.systemDefault());
        discount.setActive(discount.getUsedCount() < discount.getMaxUses() && now.isBefore(discount.getExpiredAt().toLocalDateTime()));

        return discount;
    }
}
