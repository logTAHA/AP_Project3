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

    private WalletService walletSer = WalletService.getInstance();
    private CurrentUser currUser = CurrentUser.getInstance();

    public List<Transaction> getWalletTransactions() throws Exception {
        int walletId;
        try {
            walletId = walletSer.getUserWalletId(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting user wallet ID: " + e.getMessage());
        }
        if (walletId == 0) {
            throw new Exception("User wallet not found");
        }
        try {
            return walletSer.getWalletTransactions(walletId);
        } catch (Exception e) {
            throw new Exception("Error while getting wallet transactions");
        }
    }

    public double getWalletBalance() throws Exception {
        int walletId;
        try {
            walletId = walletSer.getUserWalletId(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting user wallet ID");
        }
        if (walletId == 0) {
            throw new Exception("User wallet not found");
        }
        try {
            return walletSer.getWalletBalance(walletId);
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
            walletId = walletSer.getUserWalletId(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting user wallet");
        }

        try {
            walletSer.deposit(walletId, amount, cartNumber);
        } catch (Exception e) {
            throw new Exception(("Error while depositing: " + e.getMessage()));
        }
    }

    public void withdraw(double amount, String cartNumber) throws Exception {
        if (amount <= 0) {
            throw new Exception("Invalid withdraw amount, Must be positive");
        }
        if (cartNumber == null || !cartNumber.matches("[0-9]{16,24}")) {
            throw new Exception("Invalid withdraw cart number, must be 16 to 24 digits");
        }
        if (!"seller".equals(currUser.getRole())) {
            throw new Exception("User is not allowed to withdraw money");
        }

        int walletId;
        try {
            walletId = walletSer.getUserWalletId(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting user wallet");
        }

        if (getWalletBalance() < amount) {
            throw new Exception("Amount is greater than wallet balance");
        }

        try {
            walletSer.withdraw(walletId, amount, cartNumber);
        } catch (Exception e) {
            throw new Exception("Error while withdrawing");
        }
    }
}
