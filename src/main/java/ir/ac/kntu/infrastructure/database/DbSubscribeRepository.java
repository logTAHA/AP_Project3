package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.repository.SubscribeRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbSubscribeRepository implements SubscribeRepository {
    private static final DbSubscribeRepository instance = new DbSubscribeRepository();

    private DbSubscribeRepository() {}

    public static DbSubscribeRepository getInstance() {
        return instance;
    }

    private DbWalletRepository walletRep = DbWalletRepository.getInstance();

    @Override
    public void subscribe(int userId, double amount, int walletId, int month) throws Exception {
        String addSubQuery = "INSERT INTO subscribe (user_id, expired_at) values (?, NOW() + INTERVAL ? DAY)";
        try (Connection conn = DbConnect.getConnection()){
            conn.setAutoCommit(false);

            try (PreparedStatement addSub = conn.prepareStatement(addSubQuery, Statement.RETURN_GENERATED_KEYS)){
                addSub.setInt(1, userId);
                addSub.setInt(2, month*30);
                addSub.executeUpdate();
                int subId;
                try (ResultSet resultSet = addSub.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        subId = resultSet.getInt(1);
                    } else {
                        throw new Exception("error to get order generated key");
                    }
                }

                String note = "Subscribe for " + month + " month\nSubscribe id: " + subId;
                walletRep.transferFromWalletToPlatform(walletId, amount, note, conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw new Exception("Failed to complete subscription transaction" + e);
            }
        }
    }

    @Override
    public void moderatorSubscribeUser(int userId, int month) throws Exception {
        String addSubQuery = "INSERT INTO subscribe (user_id, expired_at) values (?, NOW() + INTERVAL ? DAY)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement addSub = conn.prepareStatement(addSubQuery)
        ){
            addSub.setInt(1, userId);
            addSub.setInt(2, month*30);
            addSub.executeUpdate();
        }
    }
}
