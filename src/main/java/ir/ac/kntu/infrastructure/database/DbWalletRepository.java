package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Transaction;
import ir.ac.kntu.domain.repository.WalletRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DbWalletRepository implements WalletRepository {
    private static final DbWalletRepository instance = new DbWalletRepository();

    private DbWalletRepository() {
    }

    public static DbWalletRepository getInstance() {
        return instance;
    }

    /// ///////////////////////////////////////
    private final int PLATFORM_WALLET = 1;

    @Override
    public int getUserWalletId(int userId) throws Exception {
        String query = "SELECT id FROM wallets WHERE user_id = ?";
        try (
                Connection connection = DbConnect.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)
        ) {
            preparedStatement.setInt(1, userId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new Exception("User wallet not found");
                }
                return resultSet.getInt("id");
            }
        } catch (Exception e) {
            throw new Exception("Error while getting user wallet ID: " + e.getMessage());
        }
    }

    @Override
    public List<Transaction> getWalletTransactions(int walletId) throws Exception {
        String query = "SELECT * FROM transactions WHERE sender_wallet_id = ? OR receiver_wallet_id = ?";
        try (
                Connection connection = DbConnect.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)
        ) {
            preparedStatement.setInt(1, walletId);
            preparedStatement.setInt(2, walletId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();
                while (resultSet.next()) {
                    Transaction transaction = new Transaction();
                    transaction.setId(resultSet.getInt("id"));
                    transaction.setType(resultSet.getString("type"));
                    transaction.setAmount(resultSet.getDouble("amount"));
                    transaction.setSenderWalletId(resultSet.getInt("sender_wallet_id"));
                    transaction.setReceiverWalletId(resultSet.getInt("receiver_wallet_id"));
                    transaction.setCartNumber(resultSet.getString("cart_number"));
                    transaction.setNote(resultSet.getString("note"));
                    transaction.setCreatedAt(resultSet.getTimestamp("created_at"));
                    transactions.add(transaction);
                }
                return transactions;
            }
        } catch (Exception e) {
            throw new Exception("Error while getting wallet transactions: " + e.getMessage());
        }
    }

    @Override
    public double getWalletBalance(int walletId) throws Exception {
        String query = "SELECT * FROM wallets WHERE id = ?";
        try (
                Connection connection = DbConnect.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)
        ) {
            preparedStatement.setInt(1, walletId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getDouble("balance");
                } else {
                    throw new Exception("No transactions found for the wallet");
                }
            }
        } catch (Exception e) {
            throw new Exception("Error while getting wallet balance: " + e.getMessage());
        }
    }

    @Override
    public void deposit(int walletId, double amount, String cartNumber) throws Exception {
        String updateBalanceSql = "UPDATE wallets SET balance = balance + ? WHERE id = ?";
        String insertTransSql = "INSERT INTO transactions (type, amount, receiver_wallet_id, cart_number, note) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DbConnect.getConnection()) {
            connection.setAutoCommit(false);
            try (
                    PreparedStatement updateStatement = connection.prepareStatement(updateBalanceSql);
                    PreparedStatement insertStatement = connection.prepareStatement(insertTransSql)
            ) {
                updateStatement.setDouble(1, amount);
                updateStatement.setInt(2, walletId);
                updateStatement.executeUpdate();

                insertStatement.setString(1, "deposit");
                insertStatement.setDouble(2, amount);
                insertStatement.setInt(3, walletId);
                insertStatement.setString(4, cartNumber);
                insertStatement.setString(5, "Deposit to wallet");
                insertStatement.executeUpdate();

                connection.commit();
                connection.setAutoCommit(true);
            } catch (Exception e) {
                connection.rollback();
                throw new Exception(e);
            }
        } catch (Exception e) {
            throw new Exception("Error while depositing money: " + e.getMessage());
        }
    }

    @Override
    public void withdraw(int walletId, double amount, String cartNumber) throws Exception {
        String updateBalanceSql = "UPDATE wallets SET balance = balance - ? WHERE id = ?";
        String insertTransSql = "INSERT INTO transactions (type, amount, sender_wallet_id, cart_number, note) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DbConnect.getConnection()) {
            connection.setAutoCommit(false);
            try (
                    PreparedStatement updateStatement = connection.prepareStatement(updateBalanceSql);
                    PreparedStatement insertStatement = connection.prepareStatement(insertTransSql)
            ) {
                updateStatement.setDouble(1, amount);
                updateStatement.setInt(2, walletId);
                updateStatement.executeUpdate();

                insertStatement.setString(1, "withdraw");
                insertStatement.setDouble(2, amount);
                insertStatement.setInt(3, walletId);
                insertStatement.setString(4, cartNumber);
                insertStatement.setString(5, "Withdraw from wallet");
                insertStatement.executeUpdate();

                connection.commit();
                connection.setAutoCommit(true);
            } catch (Exception e) {
                connection.rollback();
                throw new Exception(e);
            }
        } catch (Exception e) {
            throw new Exception("Error while depositing money: " + e.getMessage());
        }
    }

    @Override
    public void transfer(String type, int walletId, double amount, String note) throws Exception {
        try (Connection conn = DbConnect.getConnection()) {
            if ("wallet_to_platform".equals(type)) {
                transferFromWalletToPlatform(walletId, amount, note, conn);
            } else if ("platform_to_wallet".equals(type)) {
                transferFromPlatformToWallet(walletId, amount, note, conn);
            } else {
                throw new Exception("Unsupported type: " + type);
            }
        }
    }

    public void transferFromWalletToPlatform(int walletId, double amount, String note, Connection conn) throws Exception {
        String updateBalanceSql = "UPDATE wallets SET balance = balance - ? WHERE id = ?";
        String updatePlatSql = "UPDATE wallets SET balance = balance + ? WHERE id = ?";
        String insertTransSql = "INSERT INTO transactions (type, amount, sender_wallet_id, receiver_wallet_id, note) VALUES (?, ?, ?, ?, ?)";

        try (
                PreparedStatement updateStatement = conn.prepareStatement(updateBalanceSql);
                PreparedStatement platformUpdate = conn.prepareStatement(updatePlatSql);
                PreparedStatement insertStatement = conn.prepareStatement(insertTransSql)
        ) {
            conn.setAutoCommit(false);

            updateStatement.setDouble(1, amount);
            updateStatement.setInt(2, walletId);
            updateStatement.executeUpdate();

            platformUpdate.setDouble(1, amount);
            platformUpdate.setInt(2, PLATFORM_WALLET);
            platformUpdate.executeUpdate();

            insertStatement.setString(1, "transfer");
            insertStatement.setDouble(2, amount);
            insertStatement.setInt(3, walletId);
            insertStatement.setInt(4, PLATFORM_WALLET);
            insertStatement.setString(5, note);
            insertStatement.executeUpdate();

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw new Exception(e);
        }
    }

    public void transferFromPlatformToWallet(int walletId, double amount, String note, Connection conn) throws Exception {
        String updateBalanceSql = "UPDATE wallets SET balance = balance + ? WHERE id = ?";
        String updatePlatSql = "UPDATE wallets SET balance = balance - ? WHERE id = ?";
        String insertTransSql = "INSERT INTO transactions (type, amount, sender_wallet_id, receiver_wallet_id, note) VALUES (?, ?, ?, ?, ?)";

        try (
                PreparedStatement updateStatement = conn.prepareStatement(updateBalanceSql);
                PreparedStatement platformUpdate = conn.prepareStatement(updatePlatSql);
                PreparedStatement insertStatement = conn.prepareStatement(insertTransSql)
        ) {
            conn.setAutoCommit(false);

            updateStatement.setDouble(1, amount);
            updateStatement.setInt(2, walletId);
            updateStatement.executeUpdate();

            platformUpdate.setDouble(1, amount);
            platformUpdate.setInt(2, PLATFORM_WALLET);
            platformUpdate.executeUpdate();

            insertStatement.setString(1, "transfer");
            insertStatement.setDouble(2, amount);
            insertStatement.setInt(3, PLATFORM_WALLET);
            insertStatement.setInt(4, walletId);
            insertStatement.setString(5, note);
            insertStatement.executeUpdate();

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw new Exception(e);
        }
    }
}