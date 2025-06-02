package ir.ac.kntu.application.service;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.domain.repository.UserRepository;
import ir.ac.kntu.infrastructure.database.DbUserRepository;
import ir.ac.kntu.util.Calendar;

import java.sql.Timestamp;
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

    // User login
    public boolean login(String identifier, String password) throws Exception {
        String username = getUsernameIfExists(identifier);
        handleFailedLoginValidation(username);
        validatePassword(username, password);
        checkUserBlocked(username);
        installCurrentUser(username);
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

    private void installCurrentUser(String username) throws Exception {
        CurrentUser currentUser = CurrentUser.getInstance();
        int userId = userRep.getUserId(username);
        currentUser.installCurrUser(
                username,
                userRep.getEmail(username),
                userRep.getNumber(username),
                userRep.getName(username)
        );

        currentUser.installAccountInfo(
                userId,
                userRep.getUserBalance(userId),
                userRep.getUserRole(username),
                userRep.isUserVerified(username)
        );

        currentUser.installTimestamps(
                userRep.getCreateTime(username),
                userRep.getLastLoginTime(username),
                null
        );

        currentUser.installSecurityStatus(
                0,
                false
        );

    }

    private void updateLoginState(String username) throws Exception {
        userRep.updateLastLoginTime(username);
        userRep.resetUserFailedLoginAttempts(username);
        userRep.resetAccountLockUntil(username);
        userRep.addLogSuccessLogin(username);
    }


    // User signup
    public boolean signup(UserDtoUser user, String password) throws Exception {
        isUniqueFieldValid(user.getUsername(), user.getEmail(), user.getNumber());

        userRep.signup(user, password);
        userRep.addLogSignup(user.getUsername());

        return true;
    }

    public boolean registerShop(UserDtoUser user, String password, String shopName) throws Exception {
        isUniqueFieldValid(user.getUsername(), user.getEmail(), user.getNumber());

        boolean shopNameExists;
        try {
            shopNameExists = userRep.isPhoneNumberExists(shopName);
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

        userRep.registerShop(user, password, shopName);
        userRep.addLogRegisterShop(user.getUsername());

        return true;
    }

    private void isUniqueFieldValid(String username, String email, String number) throws Exception {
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

    public void confirmShopRequest(int userId) {
        String serial = generateSerial();
        System.out.println(serial + " : " + userId);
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

    public void changeNumber(String number, int userId) throws Exception {
        boolean phoneNumberExists;
        try {
            phoneNumberExists = userRep.isPhoneNumberExists(number);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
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
            throw new Exception(e.getMessage());
        }
        if (isEmailExists) {
            throw new Exception("Email is already exists");
        }

        userRep.changeField("email", email, userId);
    }
}
