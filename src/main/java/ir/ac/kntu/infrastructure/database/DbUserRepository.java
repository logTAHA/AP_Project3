package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.domain.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class DbUserRepository implements UserRepository {
    // Singleton Logic
    private static final DbUserRepository instance = new DbUserRepository();
    private UserRepositoryHelper helper = UserRepositoryHelper.getInstance();

    private DbUserRepository() {}

    public static DbUserRepository getInstance() {
        return instance;
    }

    @Override
    public boolean isUsernameExist(String username) throws Exception {
        return helper.isUsernameExist(username);
    }

    @Override
    public boolean doesUserExistByAny(String identifier) throws Exception {
        return helper.doesUserExistByAny(identifier);
    }

    @Override
    public boolean isEmailExists(String email) throws Exception {
        return helper.isEmailExists(email);
    }

    @Override
    public boolean isShopSerialExists(String shopSerial) throws Exception {
        return helper.isShopSerialExists(shopSerial);
    }

    @Override
    public boolean isPhoneNumberExists(String number) throws Exception {
        return helper.isPhoneNumberExists(number);
    }

    @Override
    public boolean isShopNameExists(String shopName) throws Exception {
        return helper.isShopNameExists(shopName);
    }


    @Override
    public boolean isNationalCodeExists(String nationalCode) throws Exception {
        return helper.isNationalCodeExists(nationalCode);
    }

    @Override
    public boolean isPasswordCorrect(String username, String password) throws Exception {
        String query = "SELECT password FROM users WHERE username = ?";
        String dbPassword = null;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    dbPassword = resultSet.getString("password");
                } else {
                    throw new Exception("User not found1");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }

        return checkHashedPassword(password, dbPassword);
    }

    private boolean checkHashedPassword(String password, String sourcePassword) {
        return BCrypt.checkpw(password, sourcePassword);
    }

    @Override
    public boolean isUserBlocked(String username) throws Exception {
        return helper.isUserBlocked(username);
    }

    @Override
    public boolean isUserVerified(String username) throws Exception {
        String query = "SELECT verified FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBoolean("verified");
                } else {
                    throw new Exception("User not found3");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }


    @Override
    public boolean isUserFailedLoginAttemptsValid(String username) throws Exception {
        String query = "SELECT failedLoginAttemptCountTemp, accountLockUntil FROM users WHERE username = ?";
        int failedAttempts = 0;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    failedAttempts = resultSet.getInt("failedLoginAttemptCountTemp");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
        return failedAttempts < 5;
    }


    @Override
    public Timestamp getUserLockUntilTime(String username) throws Exception {
        String query = "SELECT accountLockUntil FROM users WHERE username = ?";
        Timestamp accountLockUntil;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    accountLockUntil = resultSet.getTimestamp("accountLockUntil");
                } else {
                    accountLockUntil = null;
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
        return accountLockUntil;
    }

    @Override
    public void resetUserFailedLoginAttempts(String username) throws Exception {
        String query = "UPDATE users SET failedLoginAttemptCountTemp = 0 WHERE username = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }


    @Override
    public void resetAccountLockUntil(String username) throws Exception {
        String query = "UPDATE users SET accountLockUntil = null WHERE username = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }


    @Override
    public void updateLastLoginTime(String username) throws Exception {
        String query = "UPDATE users SET lastLoginTime = CURRENT_TIMESTAMP WHERE username = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }


    @Override
    public void addFailedLoginAttempt(String username) throws Exception {
        String updateQuery = "UPDATE users SET failedLoginAttemptCountTemp = failedLoginAttemptCountTemp + 1 WHERE username = ?";
        String selectQuery = "SELECT failedLoginAttemptCountTemp FROM users WHERE username = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement updateSql = conn.prepareStatement(updateQuery);
                PreparedStatement selectSql = conn.prepareStatement(selectQuery)
        ) {
            conn.setAutoCommit(false);

            updateSql.setString(1, username);
            updateSql.executeUpdate();

            selectSql.setString(1, username);
            try (ResultSet resultSet = selectSql.executeQuery()) {
                if (resultSet.next()) {
                    int attempts = resultSet.getInt("failedLoginAttemptCountTemp");
                    if (attempts >= 5) {
                        lockAccountUntil(conn, username, new Timestamp(System.currentTimeMillis() + 2 * 60 * 1000));
                    }
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public void lockAccountUntil(Connection conn, String username, Timestamp lockUntil) throws Exception {
        String query = "UPDATE users SET accountLockUntil = ? WHERE username = ?";

        try (
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setTimestamp(1, lockUntil);
            sql.setString(2, username);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }


    private void insertWallet(Connection conn, PreparedStatement addWallet, int userId) throws Exception {
        try {
            addWallet.setInt(1, userId);
            addWallet.executeUpdate();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        }
    }

    @Override
    public void signup(UserDtoUser user, String password) throws Exception {
        String addUserQuery = "INSERT INTO users (username, password, email, number, name) VALUES (?, ?, ?, ?, ?)";
        String addWalletQuery = "INSERT INTO wallets (user_id, type) VALUES (?, 'user')";

        String hashedPassword = hashPassword(password);
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement addUser = conn.prepareStatement(addUserQuery, Statement.RETURN_GENERATED_KEYS);
                PreparedStatement addWallet = conn.prepareStatement(addWalletQuery)
        ) {
            conn.setAutoCommit(false);

            addUser.setString(1, user.getUsername());
            addUser.setString(2, hashedPassword);
            addUser.setString(3, user.getEmail());
            addUser.setString(4, user.getNumber());
            addUser.setString(5, user.getName());
            addUser.executeUpdate();

            int userId;
            try (ResultSet generatedKeys = addUser.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    userId = generatedKeys.getInt(1);
                } else {
                    throw new Exception("Failed to get generated user ID.");
                }
            }

            insertWallet(conn, addWallet, userId);

            conn.commit();
            conn.setAutoCommit(true);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(5));
    }

    private int insertShop(Connection conn, UserDtoUser user, String hashedPassword) throws Exception {
        String query = "INSERT INTO users (username, password, email, number, name, national_code, shop_name, shop_serial, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'seller')";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, hashedPassword);
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getNumber());
            stmt.setString(5, user.getName());
            stmt.setString(6, user.getNationalCode());
            stmt.setString(7, user.getShopName());
            stmt.setString(8, user.getShopSerial());
            stmt.executeUpdate();

            try (ResultSet resultSet = stmt.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                } else {
                    throw new Exception("Failed to get generated user ID.");
                }
            }
        }
    }

    private void insertWallet(Connection conn, int userId) throws Exception {
        String query = "INSERT INTO wallets (user_id, type) VALUES (?, 'user')";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    private void insertVerifyRequest(Connection conn, int userId, String shopName, String optionalMessage) throws Exception {
        String query = "INSERT INTO user_requests (user_id, type, status, message) VALUES (?, 'REGISTER_SHOP', 'pending', ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setString(2, "Shop registration request for shop: " + shopName + "\nMessage: " + optionalMessage);
            stmt.executeUpdate();
        }
    }

    @Override
    public void insertVerifyRequest(int userId, String optionalMessage) throws Exception {
        String query = "INSERT INTO user_requests (user_id, type, status, message) VALUES (?, 'REGISTER_SHOP', 'pending', ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)
        ) {
            stmt.setInt(1, userId);
            stmt.setString(2, "Shop registration request for shop\nMessage: " + optionalMessage);
            stmt.executeUpdate();
        }
    }

    @Override
    public void registerShop(UserDtoUser user, String password, String optionalMessage) throws Exception {
        try (Connection conn = DbConnect.getConnection()) {
            try {
                conn.setAutoCommit(false);

                String hashedPassword = hashPassword(password);
                int userId = insertShop(conn, user, hashedPassword);
                insertWallet(conn, userId);
                insertVerifyRequest(conn, userId, user.getShopName(), optionalMessage);

                conn.commit();
                conn.setAutoCommit(true);
            } catch (Exception e) {
                conn.rollback();
                throw new Exception(e.getMessage());
            }
        }
    }

    @Override
    public void changeField(String field, String value, int userId) throws Exception {
        if (!"name".equals(field) && !"number".equals(field) && !"email".equals(field) && !"shop_name".equals(field) && !"national_code".equals(field)) {
            throw new Exception(field + " is not allow to change");
        }

        String query = "UPDATE users SET " + field + " = ? WHERE userId = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {
            sql.setString(1, value);
            sql.setInt(2, userId);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void changePassword(String password, int userId) throws Exception {
        String hashedPassword = hashPassword(password);

        String query = "UPDATE users SET password = ? WHERE userId = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {
            sql.setString(1, hashedPassword);
            sql.setInt(2, userId);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public String getUsernameByIdentifier(String identifier) throws Exception {
        return helper.getUsernameByIdentifier(identifier);
    }

    @Override
    public String getUsernameById(int userId) throws Exception {
        return helper.getUsernameById(userId);
    }

    @Override
    public String getEmail(String username) throws Exception {
        return helper.getEmail(username);
    }

    @Override
    public String getNumber(String username) throws Exception {
        return helper.getNumber(username);
    }

    @Override
    public String getName(String username) throws Exception {
        return helper.getName(username);
    }

    @Override
    public int getUserId(String username) throws Exception {
        return helper.getUserId(username);
    }

    @Override
    public double getUserBalance(int userId) throws Exception {
        return helper.getUserBalance(userId);
    }

    @Override
    public String getUserRole(String username) throws Exception {
        return helper.getUserRole(username);
    }

    @Override
    public Timestamp getCreateTime(String username) throws Exception {
        return helper.getCreateTime(username);
    }

    @Override
    public Timestamp getLastLoginTime(String username) throws Exception {
        return helper.getLastLoginTime(username);
    }

    @Override
    public Timestamp getAccountLockUntil(String username) throws Exception {
        return helper.getAccountLockUntil(username);
    }

    @Override
    public int getFailedLoginAttemptCountTemp(String username) throws Exception {
        return helper.getFailedLoginAttemptCountTemp(username);
    }

    @Override
    public String getShopFields(String field, String username) throws Exception {
        return helper.getShopFields(field, username);
    }

    @Override
    public String getUsernameByShopSerial(String shopSerial) throws Exception {
        return helper.getUsernameByShopSerial(shopSerial);
    }

    @Override
    public void addLogSuccessLogin(String username) throws Exception {
        helper.addLog(username, "LOGIN_SUCCESS");
    }

    @Override
    public void addLogFailedLogin(String username) throws Exception {
        helper.addLog(username, "LOGIN_FAILED");
    }

    @Override
    public void addLogSignup(String username) throws Exception {
        helper.addLog(username, "SIGN_UP");
    }

    @Override
    public void addLogRegisterShop(String username) throws Exception {
        helper.addLog(username, "REGISTER_SHOP_REQUEST");
    }
}