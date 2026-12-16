package stryde.service;

import stryde.dao.UserDAO;
import stryde.model.User;

public class UserService {
    private final UserDAO userDAO = new UserDAO();
    public void insert(User user) {
        userDAO.insert(user);
    }
}
