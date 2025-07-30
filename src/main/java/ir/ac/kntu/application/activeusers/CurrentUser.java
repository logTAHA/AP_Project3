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

    public void setCurrUser(String username, String email, String number, String name) {
        setUsername(username);
        setEmail(email);
        setNumber(number);
        setName(name);
    }


    public void setAccountInfo(int userId, double balance, String role, boolean isVerified) {
        setUserId(userId);
        setBalance(balance);
        setRole(role);
        setVerified(isVerified);
    }

    public void setTimestamps(Timestamp createTime, Timestamp lastLoginTime, Timestamp accountLockUntil) {
        setCreateTime(createTime);
        setLastLoginTime(lastLoginTime);
        setAccountLockUntil(accountLockUntil);
    }

    public void setSecurityStatus(int failedLoginCount, boolean isBlock) {
        setFailedLoginAttemptCountTemp(failedLoginCount);
        setUserBlocked(isBlock);
    }

    public void setShopInfo(String shopName, String shopSerial, String nationalCode) {
        setShopName(shopName);
        setShopSerial(shopSerial);
        setNationalCode(nationalCode);
    }

    public void setSubscribeInfo(boolean subscribed, Timestamp subscribeAt, Timestamp subscribedUntil) {
        setSubscribed(subscribed);
        setSubscribedAt(subscribeAt);
        setSubscribedUntil(subscribedUntil);
    }

    public void setAdminInfo(JSONArray allowedReqTypes) {
        setAllowedReqType(allowedReqTypes);
    }

    public void setModeratorInfo(int creatorId, int moderatorLevel) {
        setCreatorId(creatorId);
        setModeratorLevel(moderatorLevel);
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
