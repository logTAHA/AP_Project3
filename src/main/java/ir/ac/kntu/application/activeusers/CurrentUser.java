package ir.ac.kntu.application.activeusers;

import ir.ac.kntu.domain.model.User;
import org.json.JSONArray;

import java.sql.Timestamp;

public class CurrentUser extends User {
    // Singleton logic
    private static final CurrentUser instance = new CurrentUser();

    private CurrentUser() {
    }

    public static CurrentUser getInstance() {
        return instance;
    }

    public void installCurrUser(String username, String email, String number, String name) {
        setUsername(username);
        setEmail(email);
        setNumber(number);
        setName(name);
    }


    public void installAccountInfo(int userId, double balance, String role, boolean isVerified) {
        setUserId(userId);
        setBalance(balance);
        setRole(role);
        setVerified(isVerified);
    }

    public void installTimestamps(Timestamp createTime, Timestamp lastLoginTime, Timestamp accountLockUntil) {
        setCreateTime(createTime);
        setLastLoginTime(lastLoginTime);
        setAccountLockUntil(accountLockUntil);
    }

    public void installSecurityStatus(int failedLoginCount, boolean isBlock) {
        setFailedLoginAttemptCountTemp(failedLoginCount);
        setUserBlocked(isBlock);
    }

    public void installShopInfo(String shopName, String shopSerial, String nationalCode) {
        setShopName(shopName);
        setShopSerial(shopSerial);
        setNationalCode(nationalCode);
    }

    public void installSubscribeInfo(boolean subscribed, Timestamp subscribeAt, Timestamp subscribedUntil) {
        setSubscribed(subscribed);
        setSubscribedAt(subscribeAt);
        setSubscribedUntil(subscribedUntil);
    }

    public void installAdminInfo(JSONArray allowedReqTypes) {
        setAllowedReqType(allowedReqTypes);
    }


    @Override
    public String toString() {
        return "CurrentUser{\n" +
                "username= '" + getUsername() + "'\n" +
                "userId= " + getUserId() + "\n" +
                "balance= " + getBalance() + "\n" +
                "role= '" + getRole() + "'\n" +
                "createTime= " + getCreateTime() + "\n" +
                "lastLoginTime= " + getLastLoginTime() + "\n" +
                "accountLockUntil= " + getAccountLockUntil() + "\n" +
                "failedLoginAttemptCountTemp= " + getFailedLoginAttemptCountTemp() + "\n" +
                "isUserBlocked= " + isUserBlocked() + "\n" +
                '}';
    }
}
