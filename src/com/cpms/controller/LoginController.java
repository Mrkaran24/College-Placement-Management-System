
package com.cpms.controller;

import java.security.GeneralSecurityException;

import com.cpms.model.User;
import com.cpms.service.AuthService;

public class LoginController {

    private final AuthService authService;

    public LoginController() {
        this.authService = new AuthService();
    }

    // Handle login request
    public User login(String username, char[] password) {

        try {
            User user = authService.authenticate(
                    username, password
            );

            return user;

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Password verification failed.", e
            );
        }
    }
}
