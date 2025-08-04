package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.dto.user.UserDto;
import org.json.JSONArray;

import java.sql.Timestamp;

public interface UserRepository {
    boolean isUsernameExist(String username) throws Exception;

    boolean doesUserExistByAny(String identifier) throws Exception;

    boolean isEmailExists(String email) throws Exception;

    boolean isPhoneNumberExists(String username) throws Exception;

    boolean isShopNameExists(String username) throws Exception;

    boolean isNationalCodeExists(String username) throws Exception;

    boolean isPasswordCorrect(String username, String password) throws Exception;

    boolean isUserBlocked(String username) throws Exception;

    boolean isUserVerified(String username) throws Exception;

    boolean isUserFailedLoginAttemptsValid(String username) throws Exception;

    Timestamp getUserLockUntilTime(String username) throws Exception;

    void resetUserFailedLoginAttempts(String username) throws Exception;

    void resetAccountLockUntil(String username) throws Exception;

    void updateLastLoginTime(String username) throws Exception;

    void addFailedLoginAttempt(String username) throws Exception;

    void signup(UserDto user, String password) throws Exception;

    void registerShop(UserDto user, String password, String optionalMessage) throws Exception;

    void insertVerifyRequest(int userId, String optionalMessage) throws Exception;

    void changeField(String field, String value, int userId) throws Exception;

    void changePassword(String password, int userId) throws Exception;


    // Getters
    String getUsernameByIdentifier(String identifier) throws Exception;

    String getUsernameById(int userId) throws Exception;

    String getEmail(String username) throws Exception;

    String getNumber(String username) throws Exception;

    String getName(String username) throws Exception;

    int getUserId(String username) throws Exception;

    double getUserBalance(int userId) throws Exception;

    String getUserRole(String username) throws Exception;

    Timestamp getCreateTime(String username) throws Exception;

    Timestamp getLastLoginTime(String username) throws Exception;

    // get shop info
    String getShopFields(String field, String username) throws Exception;

    //get moderator
    int getUserModeratorLevel(int userId) throws Exception;

    int getUserCreatorId(int userId) throws Exception;

    //get admin info
    JSONArray getAdminAllowedRequestTypes(String username) throws Exception;

    // add log
    void addLogSuccessLogin(String username) throws Exception;

    void addLogFailedLogin(String username) throws Exception;

    void addLogSignup(String username) throws Exception;

    void addLogRegisterShop(String username) throws Exception;

    boolean isShopSerialExists(String shopSerial) throws Exception;

    String getUsernameByShopSerial(String shopSerial) throws Exception;

    // subscribe
    Timestamp getSubscribedAt(int userId) throws Exception;

    Timestamp getSubscribedUntil(int userId) throws Exception;
}
