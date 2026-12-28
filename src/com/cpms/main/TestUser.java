
package com.cpms.main;

import com.cpms.model.User;

public class TestUser {

    public static void main(String[] args) {

        // Create User object
        User user = new User(
                1,
                101,
                "karan",
                "hashed_password",
                "STUDENT",
                true
        );

        // Display user information
        System.out.println(user);

        // Using getter
        System.out.println("Username: " + user.getUsername());

        // Using setter
        user.setUsername("karan123");

        System.out.println("Updated Username: " + user.getUsername());
    }
}
