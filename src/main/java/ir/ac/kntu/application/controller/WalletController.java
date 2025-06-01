package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.WalletService;
import ir.ac.kntu.domain.model.Transaction;

import java.util.List;

public class WalletController {
    private static final WalletController instance = new WalletController();

    private WalletController() {
    }

    public static WalletController getInstance() {
        return instance;
    }

    private WalletService walletCon = WalletService.getInstance();
    private CurrentUser currUser = CurrentUser.getInstance();

    public List<Transaction> getWalletTransactions() throws Exception {
        int walletId;
        try {
            walletId = walletCon.getUserWalletId(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting user wallet ID: " + e.getMessage());
        }
        if (walletId == 0) {
            throw new Exception("User wallet not found");
        }
        try {
            return walletCon.getWalletTransactions(walletId);
        } catch (Exception e) {
            throw new Exception("Error while getting wallet transactions");
        }
    }

    public double getWalletBalance() throws Exception {
        int walletId;
        try {
            walletId = walletCon.getUserWalletId(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting user wallet ID");
        }
        if (walletId == 0) {
            throw new Exception("User wallet not found");
        }
        try {
            return walletCon.getWalletBalance(walletId);
        } catch (Exception e) {
            throw new Exception("Error while getting wallet balance");
        }
    }

    public void deposit(double amount, String cartNumber) throws Exception {
        if (amount <= 0 || amount > 100000000) {
            throw new Exception("Invalid deposit amount, Must be between 0 and 100,000,000");
        }
        if (cartNumber == null || !cartNumber.matches("[0-9]{16,24}")) {
            throw new Exception("Invalid deposit cart number, must be 16 to 24 digits");
        }
        if (!"user".equals(currUser.getRole())) {
            throw new Exception("User is not allowed to deposit money");
        }

        int walletId;
        try {
            walletId = walletCon.getUserWalletId(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting user wallet");
        }

        try {
            walletCon.deposit(walletId, amount, cartNumber);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}
