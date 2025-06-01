package ir.ac.kntu.application.activeusers;

import ir.ac.kntu.domain.model.User;

import java.sql.Timestamp;

public class CurrentUser extends User {
    // Singleton logic
    private static final CurrentUser instance = new CurrentUser();

    private CurrentUser() {
    }

    public static CurrentUser getInstance() {
        return instance;
    }

    public void installCurrUser(String username, String email, String number, String name, int userId, double balance,
                                String role, Timestamp createTime, Timestamp lastLoginTime, Timestamp accountLockUntil,
                                int failedLoginCount, boolean isBlock, boolean isVerified) {
        setUsername(username);
        setEmail(email);
        setNumber(number);
        setName(name);
        setUserId(userId);
        setBalance(balance);
        setRole(role);
        setCreateTime(createTime);
        setLastLoginTime(lastLoginTime);
        setAccountLockUntil(accountLockUntil);
        setFailedLoginAttemptCountTemp(failedLoginCount);
        setUserBlocked(isBlock);
        setVerified(isVerified);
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
