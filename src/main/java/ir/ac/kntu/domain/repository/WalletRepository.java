package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Transaction;

import java.util.List;

public interface WalletRepository {
    int getUserWalletId(int userId) throws Exception;

    List<Transaction> getWalletTransactions(int walletId) throws Exception;

    double getWalletBalance(int walletId) throws Exception;

    void deposit(int walletId, double amount, String cartNumber) throws Exception;

    void withdraw(int walletId, double amount, String cartNumber) throws Exception;

    void transfer(String type, int walletId, double amount, String note) throws Exception;
}
