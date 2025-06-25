package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.SubscribeService;
import ir.ac.kntu.application.service.UserService;
import ir.ac.kntu.application.service.WalletService;

public class SubscribeController {
    private static final SubscribeController instance = new SubscribeController();

    private SubscribeController() {}

    public static SubscribeController getInstance() {
        return instance;
    }

    private SubscribeService subSer = SubscribeService.getInstance();
    private WalletService walletSer = WalletService.getInstance();
    private UserService userSer = UserService.getInstance();
    private CurrentUser currentUser = CurrentUser.getInstance();

    public void subscribe(int month) throws Exception {
        if (month < 1 || month > 12) {
            throw new Exception("Invalid month");
        }

        double amount = getAmount(month);
        if (amount < 0) {
            throw new Exception("Invalid month count");
        }
        int walletId = getWalletId(currentUser.getUserId());
        double balance = getUserBalance(walletId);
        if (amount > balance) {
            throw new Exception("amount exceeds balance");
        }
        try {
            subSer.subscribe(currentUser.getUserId(), amount, walletId, month);
            userSer.updateCurrentUser(currentUser.getUsername());
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("Unable to subscribe");
        }
    }

    private double getAmount(int month) {
        return switch (month) {
            case 1 -> 110000D;
            case 3 -> 220000D;
            case 6 -> 360000D;
            case 12 -> 690000D;
            default -> -1D;
        };
    }

    private int getWalletId(int userId) throws Exception {
        try {
            return walletSer.getUserWalletId(userId);
        } catch (Exception e) {
            throw new Exception("Cannot get user wallet id");
        }
    }

    private double getUserBalance(int walletId) throws Exception {
        try {
            return walletSer.getWalletBalance(walletId);
        } catch (Exception e) {
            throw new Exception("Cannot get user balance");
        }
    }
}
