package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class DbUserRepository implements UserRepository {
    // Singleton Logic
    private static final DbUserRepository instance = new DbUserRepository();

    private DbUserRepository() {
    }

    public static DbUserRepository getInstance() {
        return instance;
    }

    @Override
    public boolean isUsernameExist(String username) throws Exception {
        String query = "SELECT 1 FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public boolean doesUserExistByAny(String identifier) throws Exception {
        String query = "SELECT 1 FROM users WHERE username = ? OR email = ? OR number = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, identifier);
            sql.setString(2, identifier);
            sql.setString(3, identifier);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public boolean isEmailExists(String email) throws Exception {
        String query = "SELECT 1 FROM users WHERE email = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, email);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public boolean isPhoneNumberExists(String number) throws Exception {
        String query = "SELECT 1 FROM users WHERE number = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, number);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public boolean isShopNameExists(String shopName) throws Exception {
        String query = "SELECT 1 FROM users WHERE shop_name = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, shopName);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }


    @Override
    public boolean isNationalCodeExists(String nationalCode) throws Exception {
        String query = "SELECT 1 FROM users WHERE national_code = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, nationalCode);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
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
                    throw new Exception("User not found");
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
        String query = "SELECT isBlock FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBoolean("isBlock");
                } else {
                    throw new Exception("User not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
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
                    throw new Exception("User not found");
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
                        lockAccountUntil(username, new Timestamp(System.currentTimeMillis() + 2 * 60 * 1000));
                    }
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }


    @Override
    public void lockAccountUntil(String username, Timestamp lockUntil) throws Exception {
        String query = "UPDATE users SET accountLockUntil = ? WHERE username = ?";

        try (
                Connection conn = DbConnect.getConnection();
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
    public void signup(String username, String password, String email, String number, String name) throws Exception {
        String addUserQuery = "INSERT INTO users (username, password, email, number, name) VALUES (?, ?, ?, ?, ?)";
        String addWalletQuery = "INSERT INTO wallets (user_id, type) VALUES (?, 'user')";

        String hashedPassword = hashPassword(password);
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement addUser = conn.prepareStatement(addUserQuery, Statement.RETURN_GENERATED_KEYS);
                PreparedStatement addWallet = conn.prepareStatement(addWalletQuery)
        ) {
            conn.setAutoCommit(false);

            addUser.setString(1, username);
            addUser.setString(2, hashedPassword);
            addUser.setString(3, email);
            addUser.setString(4, number);
            addUser.setString(5, name);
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

    private int insertUser(Connection conn, String username, String hashedPassword, String email, String number, String name, String nationalCode, String shopName) throws Exception {
        String query = "INSERT INTO users (username, password, email, number, name, national_code, shop_name, role) VALUES (?, ?, ?, ?, ?, ?, ?, 'seller')";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.setString(3, email);
            stmt.setString(4, number);
            stmt.setString(5, name);
            stmt.setString(6, nationalCode);
            stmt.setString(7, shopName);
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

    private void insertVerifyRequest(Connection conn, int userId, String shopName) throws Exception {
        String query = "INSERT INTO user_requests (user_id, type, status, message) VALUES (?, 'REGISTER_SHOP', 'pending', ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setString(2, "Shop registration request for shop: " + shopName);
            stmt.executeUpdate();
        }
    }

    @Override
    public void registerShop(String username, String password, String email, String number, String name, String shopName, String nationalCode) throws Exception {
        try (Connection conn = DbConnect.getConnection()) {
            try {
                conn.setAutoCommit(false);

                String hashedPassword = hashPassword(password);
                int userId = insertUser(conn, username, hashedPassword, email, number, name, nationalCode, shopName);
                insertWallet(conn, userId);
                insertVerifyRequest(conn, userId, shopName);

                conn.commit();
                conn.setAutoCommit(true);
            } catch (Exception e) {
                conn.rollback();
                throw new Exception(e.getMessage());
            }
        }
    }



    // Getters
    @Override
    public String getUsernameByIdentifier(String identifier) throws Exception {
        String query = "SELECT username FROM users WHERE username = ? OR email = ? OR number = ?";
        String username;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, identifier);
            sql.setString(2, identifier);
            sql.setString(3, identifier);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    username = resultSet.getString("username");
                } else {
                    throw new Exception("User not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }

        return username;
    }

    @Override
    public String getEmail(String username) throws Exception {
        String query = "SELECT email FROM users WHERE username = ?";
        String result;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    result = resultSet.getString("email");
                } else {
                    throw new Exception("User not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }

        return result;
    }

    @Override
    public String getNumber(String username) throws Exception {
        String query = "SELECT number FROM users WHERE username = ?";
        String result;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    result = resultSet.getString("number");
                } else {
                    throw new Exception("User not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }

        return result;
    }

    @Override
    public String getName(String username) throws Exception {
        String query = "SELECT name FROM users WHERE username = ?";
        String result;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    result = resultSet.getString("name");
                } else {
                    throw new Exception("User not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }

        return result;
    }


    @Override
    public int getUserId(String username) throws Exception {
        String query = "SELECT userId FROM users WHERE username = ?";
        int userId;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    userId = resultSet.getInt("userId");
                } else {
                    throw new Exception("User not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }

        return userId;
    }

    @Override
    public double getUserBalance(int userId) throws Exception {
        String query = "SELECT balance FROM wallets WHERE user_id = ?";
        double balance = 0.0;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setInt(1, userId);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    balance = resultSet.getDouble("balance");
                }
            }

        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }

        return balance;
    }

    @Override
    public String getUserRole(String username) throws Exception {
        String query = "SELECT role FROM users WHERE username = ?";
        String role = null;

        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    role = resultSet.getString("role");
                }
            }

        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }

        return role;
    }

    @Override
    public Timestamp getCreateTime(String username) throws Exception {
        String query = "SELECT createTime FROM users WHERE username = ?";
        Timestamp createTime = null;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {

            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    createTime = resultSet.getTimestamp("createTime");
                }
            }

        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }

        return createTime;
    }

    @Override
    public Timestamp getLastLoginTime(String username) throws Exception {
        String query = "SELECT lastLoginTime FROM users WHERE username = ?";
        Timestamp lastLoginTime = null;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {

            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    lastLoginTime = resultSet.getTimestamp("lastLoginTime");
                }
            }

        } catch (Exception e) {
            throw new Exception("Error retrieving lastLoginTime: " + e.getMessage(), e);
        }

        return lastLoginTime;
    }


    @Override
    public Timestamp getAccountLockUntil(String username) throws Exception {
        String query = "SELECT accountLockUntil FROM users WHERE username = ?";
        Timestamp accountLockUntil = null;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {

            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    accountLockUntil = resultSet.getTimestamp("accountLockUntil");
                }
            }

        } catch (Exception e) {
            throw new Exception("Error retrieving accountLockUntil: " + e.getMessage(), e);
        }

        return accountLockUntil;
    }

    @Override
    public int getFailedLoginAttemptCountTemp(String username) throws Exception {
        String query = "SELECT failedLoginAttemptCountTemp FROM users WHERE username = ?";
        int failedLoginCount = 0;

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {

            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    failedLoginCount = resultSet.getInt("failedLoginAttemptCountTemp");
                } else {
                    throw new Exception("User not found with username: " + username);
                }
            }

        } catch (Exception e) {
            throw new Exception("Error fetching failed login attempt count: " + e.getMessage(), e);
        }

        return failedLoginCount;
    }

    // isUserBlocked defined before and don't need to be defined again for get

    // add log
    private void addUserActivityLog(String username, String action) throws Exception {
        String query = "INSERT INTO user_activity_log (username, action) VALUES (?, ?)";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            sql.setString(2, action);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception("Error while adding user activity log: " + e.getMessage(), e);
        }
    }


    @Override
    public void addLogSuccessLogin(String username) throws Exception {
        addUserActivityLog(username, "LOGIN_SUCCESS");
    }

    @Override
    public void addLogFailedLogin(String username) throws Exception {
        addUserActivityLog(username, "LOGIN_FAILED");
    }

    @Override
    public void addLogSignup(String username) throws Exception {
        addUserActivityLog(username, "SIGN_UP");
    }

    @Override
    public void addLogRegisterShop(String username) throws Exception {
        addUserActivityLog(username, "REGISTER_SHOP_REQUEST");
    }
}
