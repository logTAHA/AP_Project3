package ir.ac.kntu.application.service;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.domain.model.dto.user.UserDto;
import ir.ac.kntu.domain.repository.UserRepository;
import ir.ac.kntu.infrastructure.database.DbUserRepository;
import ir.ac.kntu.util.Calendar;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Random;

public class UserService {
    // Singleton logics
    private static final UserService instance = new UserService();

    private UserService() {}

    public static UserService getInstance() {
        return instance;
    }

    // generals
    private final UserRepository userRep = DbUserRepository.getInstance();
    private CurrentUser currentUser = CurrentUser.getInstance();

    // shop login
    public boolean shopLogin(String shopSerial, String password) throws Exception {
        String username = userRep.getUsernameByShopSerial(shopSerial);
        handleFailedLoginValidation(username);
        validatePassword(username, password);
        checkUserBlocked(username);
        updateCurrentUser(username);
        updateLoginState(username);
        return true;
    }

    // User login
    public boolean login(String identifier, String password) throws Exception {
        String username = getUsernameIfExists(identifier);
        handleFailedLoginValidation(username);
        validatePassword(username, password);
        checkUserBlocked(username);
        updateCurrentUser(username);
        updateLoginState(username);
        return true;
    }

    private String getUsernameIfExists(String identifier) throws Exception {
        try {
            if (!userRep.doesUserExistByAny(identifier)) {
                throw new Exception("Username or password is incorrect");
            }
            return userRep.getUsernameByIdentifier(identifier);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private void handleFailedLoginValidation(String username) throws Exception {
        try {
            if (!userRep.isUserFailedLoginAttemptsValid(username)) {
                Timestamp lockUntil = userRep.getUserLockUntilTime(username);
                if (lockUntil != null) {
                    long diff = lockUntil.getTime() - Calendar.now().toEpochMilli();
                    if (diff > 0) {
                        throw new Exception("This account is locked until " + (diff / 1000) / 60 + "m " + (diff / 1000) % 60 + "s later");
                    } else {
                        userRep.resetAccountLockUntil(username);
                    }
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private void validatePassword(String username, String password) throws Exception {
        try {
            if (!userRep.isPasswordCorrect(username, password)) {
                userRep.addFailedLoginAttempt(username);
                userRep.addLogFailedLogin(username);
                throw new Exception("Username or password is incorrect");
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private void checkUserBlocked(String username) throws Exception {
        try {
            if (userRep.isUserBlocked(username)) {
                throw new Exception("You are blocked");
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public void updateCurrentUser(String username) throws Exception {
        int userId = userRep.getUserId(username);
        currentUser.setCurrUser(
                username,
                userRep.getEmail(username),
                userRep.getNumber(username),
                userRep.getName(username)
        );

        currentUser.setAccountInfo(
                userId,
                userRep.getUserBalance(userId),
                userRep.getUserRole(username),
                userRep.isUserVerified(username)
        );

        currentUser.setTimestamps(
                userRep.getCreateTime(username),
                userRep.getLastLoginTime(username),
                null
        );

        currentUser.setSecurityStatus(
                0,
                false
        );

        currentUser.setShopInfo(
                userRep.getShopFields("shop_name", username),
                userRep.getShopFields("shop_serial", username),
                userRep.getShopFields("national_code", username)
        );

        Timestamp subscribedAt = userRep.getSubscribedAt(currentUser.getUserId());
        Timestamp subscribedUntil = userRep.getSubscribedUntil(currentUser.getUserId());
        currentUser.setSubscribeInfo(
                subscribeStatus(subscribedAt, subscribedUntil),
                subscribedAt,
                subscribedUntil
        );

        currentUser.setModeratorInfo(userRep.getUserCreatorId(currentUser.getUserId()),
                userRep.getUserModeratorLevel(currentUser.getUserId())
        );

        updateAdminStatus(username);
    }

    private void updateAdminStatus(String username) throws Exception {
        currentUser.setAdminInfo(userRep.getAdminAllowedRequestTypes(username));
    }

    private boolean subscribeStatus(Timestamp subscribedAt, Timestamp subscribedUntil) {
        if (subscribedAt == null || subscribedUntil == null) {
            return false;
        }

        LocalDateTime subAt = subscribedAt.toLocalDateTime();
        LocalDateTime subUntil = subscribedUntil.toLocalDateTime();
        LocalDateTime now = LocalDateTime.ofInstant(Calendar.now(), ZoneId.systemDefault());

        return !(subAt.isAfter(now) || now.isAfter(subUntil));
    }

    private void updateLoginState(String username) throws Exception {
        userRep.updateLastLoginTime(username);
        userRep.resetUserFailedLoginAttempts(username);
        userRep.resetAccountLockUntil(username);
        userRep.addLogSuccessLogin(username);
    }

    public boolean isShopSerialExists(String shopSerial) throws Exception {
        return userRep.isShopSerialExists(shopSerial);
    }

    // User signup
    public boolean signup(UserDto user, String password) throws Exception {
        isBasicFieldsUnique(user.getUsername(), user.getEmail(), user.getNumber());

        userRep.signup(user, password);
        userRep.addLogSignup(user.getUsername());

        return true;
    }

    public boolean registerShop(UserDto user, String password) throws Exception {
        isBasicFieldsUnique(user.getUsername(), user.getEmail(), user.getNumber());

        boolean shopNameExists;
        try {
            shopNameExists = userRep.isShopNameExists(user.getShopName());
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
        if (shopNameExists) {
            throw new Exception("Shop Name is already exists");
        }

        boolean natCodeExists;
        try {
            natCodeExists = userRep.isNationalCodeExists(user.getNationalCode());
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
        if (natCodeExists) {
            throw new Exception("National Code is already exists");
        }

        user.setShopSerial(generateSerial());

        userRep.registerShop(user, password, "");
        userRep.addLogRegisterShop(user.getUsername());

        return true;
    }

    public void isBasicFieldsUnique(String username, String email, String number) throws Exception {
        // Check if the username exists
        boolean isUsernameExists;
        try {
            isUsernameExists = userRep.isUsernameExist(username);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
        if (isUsernameExists) {
            throw new Exception("Username is already exists");
        }
        // Check if the email exists
        boolean isEmailExists;
        try {
            isEmailExists = userRep.isEmailExists(email);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
        if (isEmailExists) {
            throw new Exception("Email is already exists");
        }
        // Check if the phone-number exists
        boolean phoneNumberExists;
        try {
            phoneNumberExists = userRep.isPhoneNumberExists(number);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
        if (phoneNumberExists) {
            throw new Exception("Phone-Number is already exists");
        }
    }

    private String generateSerial() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        int length = 6;
        StringBuilder serial = new StringBuilder();
        for (int i = 0; i < length; i++) {
            serial.append(characters.charAt(random.nextInt(0, characters.length())));
        }
        return serial.toString();
    }

    public void changeName(String name, int userId) throws Exception {
        userRep.changeField("name", name, userId);
    }

    public void changePassword(String password, int userId) throws Exception {
        userRep.changePassword(password, userId);
    }

    public void changeUsername(String username, int userId) throws Exception {
        boolean usernameExists;
        try {
            usernameExists = userRep.isUsernameExist(username);
        } catch (Exception e) {
            throw new Exception("error to check uniqueness of username");
        }
        if (usernameExists) {
            throw new Exception("Username is already exists");
        }

        userRep.changeField("username", username, userId);
    }

    public void changeNumber(String number, int userId) throws Exception {
        boolean phoneNumberExists;
        try {
            phoneNumberExists = userRep.isPhoneNumberExists(number);
        } catch (Exception e) {
            throw new Exception("error to check uniqueness of number");
        }
        if (phoneNumberExists) {
            throw new Exception("Phone-Number is already exists");
        }

        userRep.changeField("number", number, userId);
    }

    public void changeEmail(String email, int userId) throws Exception {
        boolean isEmailExists;
        try {
            isEmailExists = userRep.isEmailExists(email);
        } catch (Exception e) {
            throw new Exception("error to check uniqueness of email");
        }
        if (isEmailExists) {
            throw new Exception("Email is already exists");
        }

        userRep.changeField("email", email, userId);
    }

    // shop
    public void changeShopName(String shopName, int userId) throws Exception {
        if (userRep.isShopNameExists(shopName)) {
            throw new Exception("Shop Name is already exists");
        }

        userRep.changeField("shop_name", shopName, userId);
    }

    public void changeNationalCode(String nationalCode, int userId) throws Exception {
        if (userRep.isNationalCodeExists(nationalCode)) {
            throw new Exception("National Code is already exists");
        }

        userRep.changeField("national_code", nationalCode, userId);
    }

    public void newVerifyShopRequest(String optionalMessage, int userId) throws Exception {
        userRep.insertVerifyRequest(userId, optionalMessage);
    }

    // admin
    public String getUsernameById(int userId) throws Exception {
        return userRep.getUsernameById(userId);
    }

    public String getShopSerial(String username) throws Exception {
        return userRep.getShopFields("shop_serial", username);
    }

    public String getShopNationalCode(String username) throws Exception {
        return userRep.getShopFields("national_code", username);
    }

    public String getShopName(String username) throws Exception {
        return userRep.getShopFields("shop_name", username);
    }

    public String getUserEmail(String username) throws Exception {
        return userRep.getEmail(username);
    }
}
