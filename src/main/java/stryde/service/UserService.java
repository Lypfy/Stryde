package stryde.service;

import lombok.extern.java.Log;
import stryde.dao.UserDAO;
import stryde.enums.user.LoginResult;
import stryde.enums.user.RegisterResult;
import stryde.model.User;

import java.util.HashMap;
import java.util.Map;

public class UserService {
    private final UserDAO userDAO = new UserDAO();
    public boolean insert(User user) {
        return userDAO.insert(user);
    }

    public LoginResult login(String email, String password) {
        if (!userDAO.existEmail(email)) {
            return LoginResult.EMAIL_NOT_EXIST;
        }
        else if (!userDAO.login(email, password)) {
            return LoginResult.FAILED;
        }
        return LoginResult.SUCCESS;
    }

    private boolean isValidPhone(String phone) {
        if (phone.length() < 8 || phone.length() > 15) return false;
        for (int i = 0 ; i < phone.length() ; i++) {
            if (phone.charAt(i) < '0' || phone.charAt(i) > '9') return false;
        }
        return true;
    }

    public Map<String, String> validate(User user) {
        Map<String, String> errors = new HashMap<>();

        if (userDAO.existEmail(user.getEmail())) {
            errors.put("email", "This email is already registered!");
        }

        if(user.getPassword() == null && user.getPassword().length() < 8) {
            errors.put("password", "Password must be at least 8 characters long!");
        }

        else if (user.getPassword().length() > 64) {
            errors.put("password", "Password must not exceed 64 characters!");
        }

        if (user.getPhone() == null && !isValidPhone(user.getPhone())) {
            errors.put("phone", "Invalid phone number!");
        }

        return errors;
    }
}
