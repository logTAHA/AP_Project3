package ir.ac.kntu.domain.repository;

public interface SubscribeRepository {
    void subscribe(int userId, double amount, int walletId, int month) throws Exception;

    void moderatorSubscribeUser(int userId, int month) throws Exception;
}
