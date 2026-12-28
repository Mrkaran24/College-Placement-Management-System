
package com.cpms.service;

import java.security.GeneralSecurityException;

import com.cpms.dao.UserDAO;
import com.cpms.model.User;
import com.cpms.security.PasswordUtil;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // Authenticate user
    public User authenticate(
            String username, char[] password)
            throws GeneralSecurityException {

        if (username == null || username.isBlank()
                || password == null || password.length == 0) {
            return null;
        }

        try {
            User user = userDAO.findByUsername(
                    username.trim()
            );

            // Check account existence and status
            if (user == null || !user.isActive()) {
                return null;
            }

            // Verify password
            boolean valid = PasswordUtil.verifyPassword(
                    password,
                    user.getPasswordHash()
            );

            if (valid) {
                return user;
            }

            return null;

        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Unable to access the database.", e
            );
        }
    }
}
