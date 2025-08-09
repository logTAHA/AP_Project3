package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Transaction;
import ir.ac.kntu.domain.repository.WalletRepository;
import ir.ac.kntu.infrastructure.database.DbWalletRepository;

import java.util.List;

public class WalletService {
    private static final WalletService instance = new WalletService();

    private WalletService() {}

    public static WalletService getInstance() {
        return instance;
    }

    private WalletRepository walRep = DbWalletRepository.getInstance();

    public int getUserWalletId(int userId) throws Exception {
        return walRep.getUserWalletId(userId);
    }

    public List<Transaction> getWalletTransactions(int walletId) throws Exception {
        return walRep.getWalletTransactions(walletId);
    }

    public double getWalletBalance(int walletId) throws Exception {
        return walRep.getWalletBalance(walletId);
    }

    public void deposit(int walletId, double amount, String cartNumber) throws Exception {
        walRep.deposit(walletId, amount, cartNumber);
    }

    public void withdraw(int walletId, double amount, String cartNumber) throws Exception {
        walRep.withdraw(walletId, amount, cartNumber);
    }

    public void transfer(String type, int walletId, double amount, String note) throws Exception {
        walRep.transfer(type, walletId, amount, note);
    }
}
