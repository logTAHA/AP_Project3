package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.ModeratorService;
import ir.ac.kntu.application.service.UserService;
import ir.ac.kntu.domain.model.RequestType;
import ir.ac.kntu.domain.model.User;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ModeratorController {
    private static final ModeratorController instance = new ModeratorController();

    private ModeratorController() {}

    public static ModeratorController getInstance() {
        return instance;
    }

    private CurrentUser currUser = CurrentUser.getInstance();
    private ModeratorService moderatorSer = ModeratorService.getInstance();
    private UserService userSer = UserService.getInstance();

    public List<User> getAllUsers() throws Exception {
        if (currUser == null || !"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }

        return moderatorSer.getAllUsers();
    }

    public boolean canModeratorChangeUserInfo(int targetId) {
        User target;
        try {
            target = moderatorSer.getUserById(targetId);
        } catch (Exception e) {
            return false;
        }

        if (!"moderator".equals(currUser.getRole()) || currUser.getModeratorLevel() == 0) {
            return false;
        }

        // a > b means user 'a' is less important than user 'b'
        return !"moderator".equals(target.getRole()) ||
                (target.getModeratorLevel() != 0 && target.getModeratorLevel() > currUser.getModeratorLevel());
    }

    public void changeBlockStatus(boolean setToBlocked, int targetUserId) throws Exception {
        if (!canModeratorChangeUserInfo(targetUserId)) {
            throw new Exception("You are not allowed to change this user's block status");
        }

        try {
            moderatorSer.changeBlockStatus(setToBlocked, targetUserId);
        } catch (Exception e) {
            throw new Exception("Error while changing block status of user " + targetUserId);
        }
    }

    public void changeBasicInfo(int targetUserId, String field, String newValue) throws Exception {
        if (!canModeratorChangeUserInfo(targetUserId)) {
            throw new Exception("You are not allowed to change this user's basic info");
        }

        try {
            switch (field) {
                case "name" -> {
                    checkName(newValue);
                    userSer.changeName(newValue, targetUserId);
                }
                case "username" -> {
                    checkUsername(newValue);
                    userSer.changeUsername(newValue, targetUserId);
                }
                case "email" -> {
                    checkEmail(newValue);
                    userSer.changeEmail(newValue, targetUserId);
                }
                case "number" -> {
                    if (!isValidNumber(newValue)) {
                        throw new Exception("Invalid number");
                    }
                    userSer.changeNumber(newValue, targetUserId);
                }
                case "password" -> {
                    checkPassword(newValue);
                    userSer.changePassword(newValue, targetUserId);
                }
                default -> throw new Exception("Invalid field '" + field + "'");
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    private void checkEmail(String email) throws Exception {
        // Check if the email is valid
        if (email == null || email.isBlank()) {
            throw new Exception("empty email");
        }
        if (email.length() > 23) {
            throw new Exception("email too long");
        }
        Pattern pattern = Pattern.compile("^[a-zA-Z0-9._]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        Matcher matcher = pattern.matcher(email);
        if (!matcher.matches()) {
            throw new Exception("Invalid email");
        }
    }

    private boolean isValidNumber(String number) {
        // Check if the num is valid
        Pattern pattern = Pattern.compile("^[0-9]{8,15}$");
        Matcher matcher = pattern.matcher(number);
        return matcher.matches();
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

    private void checkUsername(String username) throws Exception {
        if (username == null) {
            throw new Exception("Username is null");
        } else if (username.length() > 25) {
            throw new Exception("Username length is more than 25, try shorter");
        } else if (username.length() < 3) {
            throw new Exception("Username length is less than 3");
        } else if (!username.matches("[a-zA-Z0-9_]+")) {
            throw new Exception("Invalid username: Only letters, numbers and underscores are allowed");
        }
    }

    // update admin limits
    public void changeAdminLimits(String adminLimitsStr, int targetId) throws Exception {
        // safety check
        JSONObject limits = new JSONObject(adminLimitsStr);
        JSONArray limitsArr = limits.getJSONArray("allowed_request_type");
        for (int i = 0; i < limitsArr.length(); i++) {
            RequestType type = RequestType.typeOf(limitsArr.getString(i));
            if (type == null) {
                throw new Exception("Invalid request type " + limitsArr.getString(i));
            }
        }

        try {
            moderatorSer.changeAdminLimits(limits, targetId);
        } catch (Exception e) {
            throw new Exception("Failed to change admin limits");
        }
    }
}
