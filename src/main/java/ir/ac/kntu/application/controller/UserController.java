package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.UserService;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserController {
    private static final UserController instance = new UserController();

    private UserController() {
    }

    public static UserController getInstance() {
        return instance;
    }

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
            default -> true;
        };
    }

    public UserDtoUser login(String username, String password) throws Exception {
        UserService userService = UserService.getInstance();
        boolean result;
        try {
            result = userService.login(username, password);
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception(e);
            } else {
                throw new Exception(e.getMessage());
            }
        }
        if (result) {
            UserDtoUser dto = new UserDtoUser();
            CurrentUser currUser = CurrentUser.getInstance();
            dto.setUsername(currUser.getUsername());
            dto.setEmail(currUser.getEmail());
            dto.setNumber(currUser.getNumber());
            dto.setName(currUser.getName());
            System.out.println(currUser.getRole());
            dto.setRole(currUser.getRole());
            dto.setBalance(currUser.getBalance());
            dto.setBlock(currUser.isUserBlocked());
            dto.setVerified(currUser.isVerified());
            return dto;
        }
        return null;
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

    public boolean signup(UserDtoUser user, String password) throws Exception {
        user.setName(user.getName().trim().toLowerCase());
        checkDataForSignUp(user, password);

        UserService userService = UserService.getInstance();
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

    public boolean registerShop(UserDtoUser user, String password, String shopName) throws Exception {
        user.setName(user.getName().trim().toLowerCase());

        checkDataForSignUp(user, password);

        if (shopName == null || shopName.length() < 3 || shopName.length() > 30) {
            throw new Exception("Shop Name must be between 3 to 30 char");
        }

        if (user.getNationalCode() == null || user.getNationalCode().length() < 6 || user.getNationalCode().length() > 12 || !user.getNationalCode().matches("[0-9]+")) {
            throw new Exception("National Code must be between 6 to 12 digits");
        }

        UserService userService = UserService.getInstance();
        try {
            return userService.registerShop(user, password, shopName);
        } catch (Exception e) {
            if (isMessageSecret(e.getMessage())) {
                throw new Exception("Server has problem");
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    private void checkDataForSignUp(UserDtoUser user, String password) throws Exception {
        if (user.getName().length() > 25) {
            throw new Exception("Full-Name length is more than 25, try shorter");
        } else if (user.getName().length() < 3) {
            throw new Exception("Full-Name length is less than 3, enter first and last name");
        }

        if (user.getUsername() == null || user.getUsername().length() > 20 || user.getUsername().length() < 4 || !user.getUsername().matches("[a-zA-Z0-9_]+")) {
            throw new Exception("Username must be between 4 to 20 (a-z, A-Z, 0-9, _) characters");
        }

        if (!user.getName().matches("[a-z]+(?:\\s[a-z]+)+")) {
            throw new Exception("Full-Name must contain first and last name, letters and spaces allowed");
        }
        // check email and number exists
        if (!isValidEmail(user.getEmail())) {
            throw new Exception("Email is not valid");
        }
        if (!isValidNumber(user.getNumber())) {
            throw new Exception("Phone-Number is not valid");
        }
        // checking password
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
}