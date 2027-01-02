package stryde.service;

import stryde.dao.UserDAO;
import stryde.enums.user.PasswordResult;
import stryde.enums.user.UpdateProfileResult;
import stryde.enums.user.VerifyOtpResult;
import stryde.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.mindrot.jbcrypt.BCrypt;

public class UserService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*"
                    + "@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?"
                    + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+$");
    private final UserDAO userDAO = new UserDAO();

    public boolean insert(User user) {
        return userDAO.insert(user);
    }

    public User login(String email, String password) {
        if (email == null || email.isBlank() 
            || password == null || password.isEmpty()) {
                return null;
            } 
        User user = userDAO.login(email, password);
        return user != null && user.isActive() ? user : null;
    }

    private boolean isValidFullName(String fullName) {
        return !fullName.isEmpty() && fullName.length() <= 255;
    }

    private boolean isValidPhone(String phone) {
        if (phone == null || phone.length() < 8 || phone.length() > 15) return false;
        for (int i = 0 ; i < phone.length() ; i++) {
            if (phone.charAt(i) < '0' || phone.charAt(i) > '9') return false;
        }
        return true;
    }

    public Map<String, String> validate(User user) {
        String fullName = user.getFullName();
        String email = user.getEmail();
        String phone = user.getPhone();

        fullName = fullName == null ? "" : fullName.trim();
        email = email == null ? "" : email.trim();
        phone = phone == null ? "" : phone.trim();

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);

        Map<String, String> errors = new HashMap<>();

        if (!isValidFullName(fullName)) {
            errors.put("fullName", "Full name must be between 1 and 255 characters.");
        }
        if (email.isEmpty()) {
            errors.put("email", "Please enter your email.");
        }
        else if (email.length() > 254 || !EMAIL_PATTERN.matcher(email).matches()) {
            errors.put("email", "Please enter a valid email address.");
        }
        else if (userDAO.existEmail(email)) {
            errors.put("email", "This email is already registered!");
        }

        PasswordResult passwordResult = isValidPassword(user.getPassword());
        if (passwordResult == PasswordResult.TOO_SHORT) {
            errors.put("password", "Password must be at least 8 characters long!");
        }

        else if (passwordResult == PasswordResult.TOO_LONG) {
            errors.put("password", "Password must not exceed 64 characters!");
        }

        if (!isValidPhone(phone)) {
            errors.put("phone", "Phone number must contain 8–15 digits.");
        }

        return errors;
    }

    public boolean existEmail(String email) {
        return userDAO.existEmail(email);
    }

    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public boolean updatePassword(String email, String password) {
        if (isValidPassword(password) != PasswordResult.SUCCESS) {
            return false;
        }
        return userDAO.updatePassword(email, password);
    }

    public boolean updatePasswordHash(String email, String hashedPassword) {
        if (email == null || email.isBlank()
                || hashedPassword == null || hashedPassword.isBlank()) {
            return false;
        }
        return userDAO.updatePasswordHash(email, hashedPassword);
    }

    public VerifyOtpResult verifyOtpAndResetPassword(
            String inputOtp, String sessionOtp, Long expiresAt,
            String email, String passwordHash) {
        if (expiresAt == null || System.currentTimeMillis() >= expiresAt) {
            return VerifyOtpResult.EXPIRED;
        }
        if (inputOtp == null || !inputOtp.equals(sessionOtp)) {
            return VerifyOtpResult.WRONG_OTP;
        }
        if (email == null || passwordHash == null) {
            return VerifyOtpResult.MISSING_DATA;
        }
        return updatePasswordHash(email, passwordHash)
                ? VerifyOtpResult.SUCCESS
                : VerifyOtpResult.UPDATE_FAILED;
    }

    public PasswordResult isValidPassword(String password) {
        if(password == null || password.length() < 8) {
           return PasswordResult.TOO_SHORT;
        }
        else if (password.length() > 64) {
            return PasswordResult.TOO_LONG;
        }
        return PasswordResult.SUCCESS;
    }

    public User getUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userDAO.getUserById(userId);

    }

    public boolean isAdmin(Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        User user = getUserById(userId);
        return user != null && user.isActive() && user.isAdmin();
    }

    public PasswordResult changePassword(String currentPassword, String newPassword, String confirmPassword, Long userId) {
        User user = getUserById(userId);
        if (user == null) {
            return PasswordResult.USER_NOT_FOUND;
        }
        if (currentPassword == null || currentPassword.isEmpty()
                || newPassword == null || newPassword.isEmpty()
                || confirmPassword == null || confirmPassword.isEmpty()) {
            return PasswordResult.MISSING_FIELDS;
        }
        if (!BCrypt.checkpw(currentPassword, user.getPassword())) {
            return PasswordResult.CURRENTPASSWORD_WRONG;
        }
        if (!newPassword.equals(confirmPassword)) {
            return PasswordResult.CONFIRMPASSWORD_WRONG;
        }
        PasswordResult result = isValidPassword(newPassword);
        if (result != PasswordResult.SUCCESS) {
            return result;
        }
        return updatePassword(user.getEmail(), newPassword)
                ? PasswordResult.SUCCESS : PasswordResult.UPDATE_FAILED;
    }

    public UpdateProfileResult updateProfile(Long userId, String fullName, String phone) {
        User user = getUserById(userId);
        if (user == null || !user.isActive()) {
            return UpdateProfileResult.USER_NOT_FOUND;
        }
        fullName = fullName == null ? "" : fullName.trim();
        phone = phone == null ? "" : phone.trim();

        if (!isValidFullName(fullName)) {
            return UpdateProfileResult.FULLNAME_INVALID;
        }
        if (!isValidPhone(phone)) {
            return UpdateProfileResult.PHONE_INVALID;
        }
        return userDAO.updateProfile(userId, fullName, phone)
                ? UpdateProfileResult.SUCCESS : UpdateProfileResult.FAILED;
    }

    public List<User> getListUsers(){
        return userDAO.getListUsers();
    }

    public boolean lockAccount(Long adminId, Long targetUserId) {
        try {
            if (adminId == null || adminId <= 0 || targetUserId == null
                    || targetUserId <= 0 || adminId.equals(targetUserId)) {
                return false;
            }
            if (!isAdmin(adminId)) {
                return false;
            }
            User target = getUserById(targetUserId);
            if (target == null || !target.isActive()) {
                return false;
            }
            return userDAO.lockAccount(targetUserId);
        }
        catch(Exception e) {
            System.out.println(e);
            return false;
        }
    }

    public boolean unlockAccount(Long adminId, Long targetUserId) {
        try {
            if (adminId == null || adminId <= 0 || targetUserId == null
                    || targetUserId <= 0 || adminId.equals(targetUserId)) {
                return false;
            }
            if (!isAdmin(adminId)) {
                return false;
            }
            User target = getUserById(targetUserId);
            if (target == null || target.isActive()) {
                return false;
            }
            return userDAO.unlockAccount(targetUserId);
        }
        catch(Exception e) {
            System.out.println(e);
            return false;
        }
    }
}
