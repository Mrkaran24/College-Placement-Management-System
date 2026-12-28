
package com.cpms.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.cpms.controller.LoginController;
import com.cpms.model.User;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID =1L;
    private JTextField usernameField;
    private JPasswordField passwordField;

    private JButton loginButton;
    private JButton clearButton;

    private final LoginController loginController;

    public LoginFrame() {

        loginController = new LoginController();

        setTitle("CPMS - Login");

        setSize(500, 430);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setResizable(false);

        createUI();
    }

    private void createUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));

        headerPanel.setBackground(new Color(23, 37, 84));

        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 10, 25, 10)
        );

        JLabel titleLabel = new JLabel(
                "COLLEGE PLACEMENT MANAGEMENT SYSTEM",
                JLabel.CENTER
        );

        titleLabel.setForeground(Color.WHITE);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        JLabel subtitleLabel = new JLabel(
                "User Login Portal",
                JLabel.CENTER
        );

        subtitleLabel.setForeground(Color.LIGHT_GRAY);

        subtitleLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(5, 1, 10, 10));

        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 45, 25, 45)
        );

        JLabel usernameLabel = new JLabel("Username");

        usernameField = new JTextField();

        usernameField.setPreferredSize(
                new Dimension(300, 35)
        );

        JLabel passwordLabel = new JLabel("Password");

        passwordField = new JPasswordField();

        passwordField.setPreferredSize(
                new Dimension(300, 35)
        );

        formPanel.add(usernameLabel);
        formPanel.add(usernameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);

        // Buttons
        JPanel buttonPanel = new JPanel();

        buttonPanel.setBackground(Color.WHITE);

        loginButton = new JButton("Login");

        clearButton = new JButton("Clear");

        loginButton.setBackground(new Color(37, 99, 235));
        loginButton.setForeground(Color.WHITE);

        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);

        // Add components
        JPanel centerPanel = new JPanel(new BorderLayout());

        centerPanel.setBackground(Color.WHITE);

        centerPanel.add(formPanel, BorderLayout.CENTER);

        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Button Actions
        loginButton.addActionListener(e -> handleLogin());

        clearButton.addActionListener(e -> clearFields());

        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {

        String username = usernameField.getText().trim();

        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

            Arrays.fill(password, '\0');

            return;
        }

        try {

            loginButton.setEnabled(false);

            User user = loginController.login(
                    username, password
            );

            if (user != null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Welcome, " + user.getUsername() + "!",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                DashboardFrame dashboard =
                        new DashboardFrame(user);

                dashboard.setVisible(true);

                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Authentication service error. Please contact the administrator.",
                    "System Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();

        } finally {

            Arrays.fill(password, '\0');

            passwordField.setText("");

            loginButton.setEnabled(true);
        }
    }

    private void clearFields() {

        usernameField.setText("");

        passwordField.setText("");

        usernameField.requestFocus();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            LoginFrame frame = new LoginFrame();

            frame.setVisible(true);

        });
    }
}
