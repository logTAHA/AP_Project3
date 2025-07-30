package ir.ac.kntu.domain.model;

import org.json.JSONArray;

import java.sql.Timestamp;

public class User {
    private String username;
    private int userId;
    private double balance = 0;
    private String email;
    private String number;
    private String name;
    private String role;
    private String shopName;
    private String shopSerial;
    private String nationalCode;
    private Timestamp createTime;
    private Timestamp lastLoginTime;
    private Timestamp accountLockUntil = null;
    private int failedLoginCount = 0;
    private boolean isUserBlocked = false;
    private boolean isVerified = false;
    // subscribe
    private boolean isSubscribed = false;
    private Timestamp subscribedAt;
    private Timestamp subscribedUntil;
    // admin limits
    private JSONArray allowedReqType;
    // moderator
    private int creatorId;
    private int moderatorLevel;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public Timestamp getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Timestamp lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public boolean isUserBlocked() {
        return isUserBlocked;
    }

    public void setUserBlocked(boolean userBlocked) {
        isUserBlocked = userBlocked;
    }

    public Timestamp getAccountLockUntil() {
        return accountLockUntil;
    }

    public void setAccountLockUntil(Timestamp accountLockUntil) {
        this.accountLockUntil = accountLockUntil;
    }

    public int getFailedLoginAttemptCountTemp() {
        return failedLoginCount;
    }

    public void setFailedLoginAttemptCountTemp(int failedLoginCount) {
        this.failedLoginCount = failedLoginCount;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getShopSerial() {
        return shopSerial;
    }

    public void setShopSerial(String shopSerial) {
        this.shopSerial = shopSerial;
    }

    public String getNationalCode() {
        return nationalCode;
    }

    public void setNationalCode(String nationalCode) {
        this.nationalCode = nationalCode;
    }

    public int getFailedLoginCount() {
        return failedLoginCount;
    }

    public void setFailedLoginCount(int failedLoginCount) {
        this.failedLoginCount = failedLoginCount;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public boolean isSubscribed() {
        return isSubscribed;
    }

    public void setSubscribed(boolean subscribed) {
        isSubscribed = subscribed;
    }

    public Timestamp getSubscribedAt() {
        return subscribedAt;
    }

    public void setSubscribedAt(Timestamp subscribedAt) {
        this.subscribedAt = subscribedAt;
    }

    public Timestamp getSubscribedUntil() {
        return subscribedUntil;
    }

    public void setSubscribedUntil(Timestamp subscribedUntil) {
        this.subscribedUntil = subscribedUntil;
    }

    public JSONArray getAllowedReqType() {
        return allowedReqType;
    }

    public void setAllowedReqType(JSONArray allowedReqType) {
        this.allowedReqType = allowedReqType;
    }

    public int getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(int creatorId) {
        this.creatorId = creatorId;
    }

    public int getModeratorLevel() {
        return moderatorLevel;
    }

    public void setModeratorLevel(int moderatorLevel) {
        this.moderatorLevel = moderatorLevel;
    }
}
