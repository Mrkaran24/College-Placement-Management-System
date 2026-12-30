
package com.cpms.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.cpms.model.User;

public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color NAVY = new Color(25, 38, 83);
    private static final Color DARK = new Color(43, 43, 43);
    private static final Color CARD = new Color(58, 58, 58);
    private static final Color BLUE = new Color(39, 100, 235);
    private static final Color WHITE = new Color(245, 245, 245);
    private static final Color MUTED = new Color(190, 190, 190);

    private final User user;

    public DashboardFrame(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        this.user = user;

        setTitle("CPMS - Dashboard");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(750, 550));

        createUI();
    }

    private void createUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DARK);

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(NAVY);
        headerPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("CPMS Dashboard");
        titleLabel.setForeground(WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + user.getUsername());

        welcomeLabel.setForeground(MUTED);
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        titlePanel.add(titleLabel);
        titlePanel.add(welcomeLabel);

        JPanel headerRight = new JPanel(new GridLayout(2, 1, 0, 8));
        headerRight.setOpaque(false);

        JLabel roleLabel = new JLabel(
                "ROLE: " + user.getUserRole(),
                SwingConstants.RIGHT);

        roleLabel.setForeground(WHITE);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(BLUE);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        headerRight.add(roleLabel);
        headerRight.add(logoutButton);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(headerRight, BorderLayout.EAST);

        // MAIN CONTENT
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(DARK);
        contentPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel sectionTitle = new JLabel(getDashboardHeading());
        sectionTitle.setForeground(WHITE);
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel sectionSubtitle = new JLabel(
                "Select a module to continue.");

        sectionSubtitle.setForeground(MUTED);
        sectionSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        headingPanel.setOpaque(false);
        headingPanel.setBorder(new EmptyBorder(0, 0, 25, 0));

        headingPanel.add(sectionTitle);
        headingPanel.add(sectionSubtitle);

        // MODULE CARDS
        JPanel cardsPanel = new JPanel(new GridLayout(0, 3, 18, 18));
        cardsPanel.setOpaque(false);

        addRoleModules(cardsPanel);

        contentPanel.add(headingPanel, BorderLayout.NORTH);
        contentPanel.add(cardsPanel, BorderLayout.CENTER);

        // FOOTER
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(NAVY);
        footerPanel.setBorder(new EmptyBorder(13, 20, 13, 20));

        JLabel footerLabel = new JLabel(
                "College Placement Management System");

        footerLabel.setForeground(MUTED);
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        footerPanel.add(footerLabel, BorderLayout.CENTER);

        // ADD PANELS
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // LOGOUT ACTION
        logoutButton.addActionListener(e -> logout());
    }

    // DASHBOARD HEADING
    private String getDashboardHeading() {

        switch (user.getUserRole()) {

            case "ADMIN":
                return "Administrator Dashboard";

            case "STUDENT":
                return "Student Dashboard";

            case "PLACEMENT_OFFICER":
                return "Placement Officer Dashboard";

            default:
                return "User Dashboard";
        }
    }

    // ROLE-BASED MODULES
    private void addRoleModules(JPanel panel) {

        switch (user.getUserRole()) {

            case "ADMIN":

                addModule(panel, "Student Management",
                        "Manage student records.");

                addModule(panel, "Company Management",
                        "Manage registered companies.");

                addModule(panel, "Job Management",
                        "Create and manage job openings.");

                addModule(panel, "Application Management",
                        "View and manage applications.");

                addModule(panel, "Placement Reports",
                        "View placement information.");

                addModule(panel, "User Management",
                        "Manage system accounts.");

                break;

            case "STUDENT":

                addModule(panel, "My Profile",
                        "View your student information.");

                addModule(panel, "Available Jobs",
                        "Explore available job opportunities.");

                addModule(panel, "Apply for Jobs",
                        "View jobs and apply for opportunities.");

                addModule(panel, "My Applications",
                        "Track your application status.");

                addModule(panel, "Interview Details",
                        "View your interview information.");

                addModule(panel, "Placement Status",
                        "View your placement progress.");

                break;

            case "PLACEMENT_OFFICER":

                addModule(panel, "Student Management",
                        "View and manage student records.");

                addModule(panel, "Company Management",
                        "Manage company information.");

                addModule(panel, "Job Management",
                        "Manage job opportunities.");

                addModule(panel, "Application Review",
                        "Review student applications.");

                addModule(panel, "Interview Management",
                        "Manage interview schedules.");

                addModule(panel, "Placement Reports",
                        "Generate placement reports.");

                break;

            default:

                addModule(panel, "Account Information",
                        "View your account details.");

                break;
        }
    }

    // CREATE MODULE CARD AND CONNECT ITS BUTTON
    private void addModule(
            JPanel panel, String moduleName, String description) {

        JPanel card = new JPanel(new BorderLayout(8, 12));
        card.setBackground(CARD);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80)),
                new EmptyBorder(18, 15, 18, 15)));

        JLabel nameLabel = new JLabel(moduleName);
        nameLabel.setForeground(WHITE);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel descriptionLabel = new JLabel(
                "<html>" + description + "</html>");

        descriptionLabel.setForeground(MUTED);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JButton openButton = new JButton("Open Module");
        openButton.setBackground(BLUE);
        openButton.setForeground(Color.WHITE);
        openButton.setFocusPainted(false);
        openButton.setBorderPainted(false);
        openButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        card.add(nameLabel, BorderLayout.NORTH);
        card.add(descriptionLabel, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);

        // MODULE BUTTON ACTION
        openButton.addActionListener(e -> {

            if ("Student Management".equals(moduleName)) {

                StudentManagementFrame frame =
                        new StudentManagementFrame(user);

                frame.setVisible(true);

            } else if ("Company Management".equals(moduleName)) {

                CompanyManagementFrame frame =
                        new CompanyManagementFrame(user);

                frame.setVisible(true);

            } else if ("Job Management".equals(moduleName)) {

                JobManagementFrame frame =
                        new JobManagementFrame(user);

                frame.setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        moduleName + " will be implemented next.",
                        "Module Information",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        panel.add(card);
    }

    // LOGOUT
    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
