package controller;

import dao.UserDAO;
import model.User;

public class UserController {

    private UserDAO userDAO;
    private static User currentUser;

    public UserController() {
        this.userDAO = new UserDAO();
    }

    public boolean login(String name, String password) {

        User u = userDAO.findByUsernameAndPassword(name, password);

        if (u != null) {
            currentUser = u;
            return true;
        }

        return false;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public String getRole() {
        if (currentUser != null) {
            return currentUser.getRole().name();
        }
        return null;
    }


}
