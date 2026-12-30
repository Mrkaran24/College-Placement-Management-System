package com.cpms.main;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;


import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

import com.cpms.database.DBConnection;
import com.cpms.security.PasswordUtil;

public class CreateAdminAccount {

    public static void main(String[] args) {

        String username = JOptionPane.showInputDialog(
                null, "Enter ADMIN username:");

        if (username == null || username.trim().isEmpty()) {
            return;
        }

        JPasswordField passwordField = new JPasswordField(18);

        char defaultEchoChar = passwordField.getEchoChar();

        JButton eyeButton = new JButton("👁");
        eyeButton.setFocusable(false);

        eyeButton.addActionListener(e -> {
            if (passwordField.getEchoChar() == 0) {
                passwordField.setEchoChar(defaultEchoChar);
                eyeButton.setText("👁");
            } else {
                passwordField.setEchoChar((char) 0);
                eyeButton.setText("🙈");
            }
        });

        JPanel passwordPanel = new JPanel(new BorderLayout(5, 0));

        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(eyeButton, BorderLayout.EAST);

        int result = JOptionPane.showConfirmDialog(
                null,
                passwordPanel,
                "Enter ADMIN password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        char[] password = passwordField.getPassword();

        try {
            if (password.length < 12) {
                JOptionPane.showMessageDialog(
                        null,
                        "Use a password with at least 12 characters."
                );
                return;
            }

            String passwordHash =
                    PasswordUtil.hashPassword(password);

            String sql = """
                    INSERT INTO CPMS_USERS
                    (USERNAME, PASSWORD_HASH, ROLE, IS_ACTIVE)
                    VALUES (?, ?, 'ADMIN', 'Y')
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username.trim());
                ps.setString(2, passwordHash);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                            null,
                            "ADMIN account created successfully!"
                    );
                }
            }

        } catch (GeneralSecurityException | SQLException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Account creation failed: " + e.getMessage()
            );

        } finally {
            Arrays.fill(password, '\0');
        }
    }
}