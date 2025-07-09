package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.UserService;
import ir.ac.kntu.domain.model.dto.user.UserDto;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserController {
    private static final UserController instance = new UserController();

    private UserController() {}

    public static UserController getInstance() {
        return instance;
    }

    private UserService userService = UserService.getInstance();
    private CurrentUser currUser = CurrentUser.getInstance();

    private boolean isMessageSecret(String message) {
        Pattern pattern = Pattern.compile("^This account is locked until \\d+m \\d+s later$");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return false;
        }

        return switch (message) {
            case "Username or password is incorrect" -> false;
            case "You are blocked" -> false;
            case "Unable connecting to the server" -> false;
            case "Username is already exists" -> false;
            case "Email is already exists" -> false;
            case "Phone-Number is already exists" -> false;
            case "Shop Name is already exists" -> false;
            case "National Code is already exists" -> false;
            default -> true;
        };
    }

    private UserDto shopLogin(String shopSerial, String password) throws Exception {
        boolean result;
        try {
            result = userService.shopLogin(shopSerial, password);
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("Unable to login");
            } else {
                throw new Exception(e.getMessage());
            }
        }

        if (result) {
            return getUserDto();
        }
        return null;
    }

    public UserDto login(String identifier, String password) throws Exception {
        try {
            if (userService.isShopSerialExists(identifier)) {
                return shopLogin(identifier, password);
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }

        boolean result;
        try {
            result = userService.login(identifier, password);
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("Unable to login");
            } else {
                throw new Exception(e.getMessage());
            }
        }

        if ("seller".equals(currUser.getRole())) {
            throw new Exception("Login with Your Shop serial: \"" + currUser.getShopSerial() + "\"");
        }

        if (result) {
            return getUserDto();
        }
        return null;
    }

    public UserDto updateUserStatus() throws Exception {
        if (currUser == null || currUser.getUserId() <= 0) {
            throw new Exception("You can't update user status");
        }

        try {
            userService.updateCurrentUser(currUser.getUsername());
        } catch (Exception e) {
            throw new Exception("Can't update user status");
        }

        return getUserDto();
    }

    private UserDto getUserDto() {
        UserDto dto = new UserDto();
        dto.setUsername(currUser.getUsername());
        dto.setEmail(currUser.getEmail());
        dto.setNumber(currUser.getNumber());
        dto.setName(currUser.getName());
        dto.setRole(currUser.getRole());
        dto.setBalance(currUser.getBalance());
        dto.setBlock(currUser.isUserBlocked());
        dto.setVerified(currUser.isVerified());
        if ("seller".equals(currUser.getRole())) {
            dto.setShopSerial(currUser.getShopSerial());
            dto.setShopName(currUser.getShopName());
            dto.setNationalCode(currUser.getNationalCode());
        }
        dto.setSubscribed(currUser.isSubscribed());
        if (currUser.isSubscribed()) {
            dto.setSubscribedAt(currUser.getSubscribedAt().toLocalDateTime());
            dto.setSubscribedUntil(currUser.getSubscribedUntil().toLocalDateTime());
        }
        dto.setAllowedReqType(currUser.getAllowedReqType());
        return dto;
    }

    private boolean isValidEmail(String email) {
        // Check if the email is valid
        Pattern pattern = Pattern.compile("^[a-zA-Z0-9._]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    private boolean isValidNumber(String number) {
        // Check if the num is valid
        Pattern pattern = Pattern.compile("^[0-9]{8,15}$");
        Matcher matcher = pattern.matcher(number);
        return matcher.matches();
    }

    public boolean signup(UserDto user, String password) throws Exception {
        user.setName(user.getName().trim().toLowerCase());
        checkDataForSignUp(user, password);

        try {
            return userService.signup(user, password);
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("Server has problem");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    public boolean registerShop(UserDto user, String password) throws Exception {
        if (user == null) {
            throw new Exception("User data is null");
        }

        user.setName(user.getName().trim().toLowerCase());

        checkDataForSignUp(user, password);

        if (user.getShopName() == null || user.getShopName().length() < 3 || user.getShopName().length() > 30) {
            throw new Exception("Shop Name must be between 3 to 30 char");
        }

        if (user.getNationalCode() == null || user.getNationalCode().length() < 6 || user.getNationalCode().length() > 12 || !user.getNationalCode().matches("[0-9]+")) {
            throw new Exception("National Code must be between 6 to 12 digits");
        }
        try {
            return userService.registerShop(user, password);
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("Server has problem");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    private void checkDataForSignUp(UserDto user, String password) throws Exception {
        checkName(user.getName());

        if (user.getUsername() == null || user.getUsername().length() > 20 || user.getUsername().length() < 4 || !user.getUsername().matches("[a-zA-Z0-9_]+")) {
            throw new Exception("Username must be between 4 to 20 (a-z, A-Z, 0-9, _) characters");
        }

        // check email and number exists
        if (!isValidEmail(user.getEmail())) {
            throw new Exception("Email is not valid");
        }
        if (!isValidNumber(user.getNumber())) {
            throw new Exception("Phone-Number is not valid");
        }
        // checking password
        checkPassword(password);
    }

    private void checkName(String name) throws Exception {
        if (name == null) {
            throw new Exception("Name is null");
        } else if (name.length() > 25) {
            throw new Exception("Full-Name length is more than 25, try shorter");
        } else if (name.length() < 3) {
            throw new Exception("Full-Name length is less than 3, enter first and last name");
        } else if (!name.matches("[a-zA-Z]+(?:\\s[a-zA-Z]+)+")) {
            throw new Exception("Full-Name must contain first and last name, letters and spaces allowed");
        }
    }

    private void checkPassword(String password) throws Exception {
        if (password.length() < 8) {
            throw new Exception("Password length must be more than 8");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new Exception("Password must contain at least one lowercase letter");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new Exception("Password must contain at least one uppercase letter");
        }
        if (!password.matches(".*\\d.*")) {
            throw new Exception("Password must contain at least one digit");
        }
        if (!password.matches(".*[!@#$%^&*()_+=\\[\\]{};:<>|./?,-].*")) {
            throw new Exception("Password must contain at least one specific character");
        }
    }

    public void changeName(String name) throws Exception {
        checkName(name);

        try {
            userService.changeName(name, currUser.getUserId());
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("unable to connect to the server");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    public void changePassword(String password) throws Exception {
        checkPassword(password);

        try {
            userService.changePassword(password, currUser.getUserId());
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("Server has problem");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    public void changeEmail(String email) throws Exception {
        if (!isValidEmail(email)) {
            throw new Exception("Email is not valid");
        }

        try {
            userService.changeEmail(email, currUser.getUserId());
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("Server has problem");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    public void changeNumber(String number) throws Exception {
        if (!isValidNumber(number)) {
            throw new Exception("Number is not valid");
        }

        try {
            userService.changeNumber(number, currUser.getUserId());
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("Server has problem");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    // change shop details
    public void changeShopName(String newShopName) throws Exception {
        if (!"seller".equals(currUser.getRole())) {
            throw new Exception("You are not a seller, you can't change shop name");
        }

        if (newShopName == null || newShopName.length() < 3 || newShopName.length() > 30 || !newShopName.matches("[a-zA-Z0-9_ ]+")) {
            throw new Exception("Shop Name must be between 3 to 30");
        }

        try {
            userService.changeShopName(newShopName, currUser.getUserId());
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("unable to connect to the server");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    public void changeNationalCode(String nationalCode) throws Exception {
        if (!"seller".equals(currUser.getRole())) {
            throw new Exception("You are not a seller, you can't change national code");
        }

        if (nationalCode == null || nationalCode.length() < 6 || nationalCode.length() > 12 || !nationalCode.matches("[0-9]+")) {
            throw new Exception("National Code must be between 6 to 12 digits");
        }

        try {
            userService.changeNationalCode(nationalCode, currUser.getUserId());
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("unable to connect to the server");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    public void newVerifyShopRequest(String message) throws Exception {
        if (!"seller".equals(currUser.getRole())) {
            throw new Exception("You are not a seller, you can't add new request");
        }

        if (message == null || message.length() > 250) {
            throw new Exception("Message must be less than 250 characters");
        }

        try {
            userService.newVerifyShopRequest(message, currUser.getUserId());
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("unable to connect to the server");
            } else {
                throw new Exception(e.getMessage() + "22");
            }
        }
    }

    // admin
    public String getShopNationalCode(int userId) throws Exception {
        if (!"admin".equals(currUser.getRole())) {
            throw new Exception("You are not admin");
        }

        String username;
        try {
            username = userService.getUsernameById(userId);
        } catch (Exception e) {
            throw new Exception("Error while getting username by userId");
        }

        try {
            return userService.getShopNationalCode(username);
        } catch (Exception e) {
            throw new Exception("Unable to connect to the server");
        }
    }

    public String getShopName(int userId) throws Exception {
        if (!"admin".equals(currUser.getRole())) {
            throw new Exception("You are not admin");
        }

        String username;
        try {
            username = userService.getUsernameById(userId);
        } catch (Exception e) {
            throw new Exception("Error while getting username by userId");
        }

        try {
            return userService.getShopName(username);
        } catch (Exception e) {
            throw new Exception("Unable to connect to the server");
        }
    }

    public String getUserUsername(int userId) throws Exception {
        if (!"admin".equals(currUser.getRole())) {
            throw new Exception("You are not admin");
        }

        String username;
        try {
            username = userService.getUsernameById(userId);
        } catch (Exception e) {
            throw new Exception("Error while getting username by userId");
        }
        return username;
    }

    public String getUserEmail(int userId) throws Exception {
        if (!"admin".equals(currUser.getRole())) {
            throw new Exception("You are not admin");
        }

        String username;
        try {
            username = userService.getUsernameById(userId);
        } catch (Exception e) {
            throw new Exception("Error while getting username by userId");
        }

        try {
            return userService.getUserEmail(username);
        } catch (Exception e) {
            throw new Exception("Unable to connect to the server");
        }
    }
}