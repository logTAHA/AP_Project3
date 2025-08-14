package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.ModeratorService;
import ir.ac.kntu.application.service.UserService;
import ir.ac.kntu.domain.model.*;
import ir.ac.kntu.util.Calendar;
import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;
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
    private DecimalFormat decFormat = new DecimalFormat("#,###");
    private DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private Random random = new Random();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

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
    private void checkAdminLimits(JSONArray limitsArr) throws Exception {
        if (limitsArr == null) {
            throw new Exception("Limits array is null");
        }
        for (int i = 0; i < limitsArr.length(); i++) {
            RequestType type = RequestType.typeOf(limitsArr.getString(i));
            if (type == null) {
                throw new Exception("Invalid request type " + limitsArr.getString(i));
            }
        }
    }

    public void changeAdminLimits(String adminLimitsStr, int targetId) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }
        // safety check
        if (adminLimitsStr == null) {
            throw new Exception("Admin limits is null");
        }
        JSONObject limits = new JSONObject(adminLimitsStr);
        JSONArray limitsArr = limits.getJSONArray("allowed_request_type");
        checkAdminLimits(limitsArr);
        try {
            moderatorSer.changeAdminLimits(limits, targetId);
        } catch (Exception e) {
            throw new Exception("Failed to change admin limits");
        }
    }

    // create users
    public void createAdmin(User user, String password) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("Current user is not moderator");
        }

        checkBasicInfo(user, password);
        checkAdminLimits(user.getAllowedReqType());

        user.setCreatorId(currUser.getUserId());
        user.setRole("admin");

        try {
            moderatorSer.createAdmin(user, password);
        } catch (Exception e) {
            throw new Exception("Failed to create admin");
        }
    }

    public void createModerator(User user, String password) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("Current user is not moderator");
        }

        checkBasicInfo(user, password);

        user.setCreatorId(currUser.getUserId());
        user.setModeratorLevel(currUser.getModeratorLevel() + 1);
        user.setRole("moderator");

        try {
            moderatorSer.createModerator(user, password);
        } catch (Exception e) {
            throw new Exception("Failed to create moderator");
        }
    }

    // checkers for create user
    private void checkBasicInfo(User user, String password) throws Exception {
        if (user == null) {
            throw new Exception("User is null");
        }
        if ("admin".equals(user.getRole())) {
            throw new Exception("User is not admin");
        }
        checkUsername(user.getUsername());
        checkName(user.getName());
        checkEmail(user.getEmail());
        if (!isValidNumber(user.getNumber())) {
            throw new Exception("Invalid number");
        }

        checkPassword(password);

        userSer.isBasicFieldsUnique(user.getUsername(), user.getEmail(), user.getNumber());
    }

    /// activities ///////////////////////////////////////////////////////////////////////////////////
    public Map<User, List<Product>> getSellers(int month) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }

        try {
            return moderatorSer.getSellers(month);
        } catch (Exception e) {
            throw new Exception("Failed to get sellers");
        }
    }

    public void rewardSeller(int userId, long amount, String note) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }

        note = "moderator " + currUser.getName() + " (" + currUser.getUserId() + ") send a reward\n" + "amount: " + decFormat.format(amount) + "\n" + note;
        try {
            moderatorSer.rewardSeller(userId, amount, note);
        } catch (Exception e) {
            throw new Exception("Failed to reward seller");
        }
    }

    public Map<User, List<Order>> getUsers(int month) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }

        try {
            return moderatorSer.getUsers(month);
        } catch (Exception e) {
            throw new Exception("Failed to get sellers");
        }
    }

    public void giftSubscribe(int userId, int month, String moderatorMessage) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }

        if (month < 1 || month > 24) {
            throw new Exception("Invalid month, must be between 1 and 24");
        }

        checkUserSubscribe(userId);

        Notification notif = new Notification();
        notif.setUserId(userId);
        notif.setTitle("Received a Gift Subscription!");
        String message = "Moderator " + currUser.getName() + " (" + currUser.getUserId() + ") have subscribed you to plus for " + month + " months";
        if (moderatorMessage != null && !moderatorMessage.isBlank()) {
            message += "\nModerator message: " + moderatorMessage;
        }
        notif.setMessage(message);
        notif.setType("info");
        moderatorSer.giftSubscribe(userId, month, notif);
    }

    private void checkUserSubscribe(int userId) throws Exception {
        User user;
        try {
            user = moderatorSer.getUserById(userId);
        } catch (Exception e) {
            throw new Exception("Failed to check user");
        }

        if (user == null) {
            throw new Exception("User is null");
        }

        if (user.isUserBlocked()) {
            throw new Exception("User is blocked");
        }

        if (user.isSubscribed()) {
            throw new Exception("User is already subscribed until " + dateFormat.format(user.getSubscribedUntil().toLocalDateTime()));
        }
    }

    public void addGeneralDiscount(Discount discount, String moderatorMessage) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }

        checkDiscount(discount);

        String code = generateCode();
        discount.setCode(code);
        discount.setDescription(discount.getDescription() + "\ncreated by Moderator: " + currUser.getName() + " ("+ currUser.getUserId() + ")");

        Notification notif = new Notification();
        notif.setUserId(0);
        notif.setTitle("New General Discount");
        String message = "a general discount with code '" + code + "' added";
        if (moderatorMessage != null && !moderatorMessage.isBlank()) {
            message += "\nModerator message: " + moderatorMessage;
        }
        notif.setMessage(message);
        notif.setType("new_discount");

        try {
            moderatorSer.addGeneralDiscount(discount, notif);
        } catch (Exception e) {
            throw new Exception("Failed to gift discount");
        }
    }

    public void giftDiscount(Discount discount, String moderatorMessage) throws Exception {
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }

        checkDiscount(discount);

        String code = generateCode();
        discount.setCode(code);
        discount.setDescription(discount.getDescription() + "\ncreated by Moderator: " + currUser.getName() + " ("+ currUser.getUserId() + ")");

        Notification notif = new Notification();
        notif.setUserId(discount.getUserId());
        notif.setTitle("You have Received a Discount");
        String message = "Moderator " + currUser.getName() + " (" + currUser.getUserId() + ") have gave you a discount with code '" + code + "'";
        if (moderatorMessage != null && !moderatorMessage.isBlank()) {
            message += "\nModerator message: " + moderatorMessage;
        }
        notif.setMessage(message);
        notif.setType("new_discount");

        try {
            moderatorSer.giftDiscount(discount, notif);
        } catch (Exception e) {
            throw new Exception("Failed to gift discount");
        }
    }

    private void checkDiscount(Discount discount) throws Exception {
        if (discount == null) {
            throw new Exception("Discount is null");
        }

        if (discount.getUserId() != null && moderatorSer.getUserById(discount.getUserId()).isUserBlocked()) {
            throw new Exception("User is blocked");
        }

        if (discount.getDiscountValue() < 0) {
            throw new Exception("Discount value is negative");
        }

        if ("percentage".equals(discount.getDiscountType()) && discount.getDiscountValue() > 100) {
            throw new Exception("Discount type is percentage and value is not between 0 and 100");
        }

        LocalDateTime now = LocalDateTime.ofInstant(Calendar.now(), ZoneId.systemDefault());

        if (discount.getExpiredAt().toLocalDateTime().isBefore(now)) {
            throw new Exception("Discount already expired");
        }
    }

    public String generateCode() {
        int length = random.nextInt(5) + 6;
        StringBuilder code = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }

    public void addGeneralMessage(Notification notif) throws Exception{
        if (!"moderator".equals(currUser.getRole())) {
            throw new Exception("you are not moderator");
        }

        notif.setUserId(0);
        notif.setType("general_message");
        notif.setObjectId(0);
        notif.setMessage(notif.getMessage() + "\ncreated by Moderator: " + currUser.getName() + " ("+ currUser.getUserId() + ")");

        try {
            moderatorSer.addGeneralMessage(notif);
        } catch (Exception e) {
            throw new Exception("Failed to add message");
        }
    }
}