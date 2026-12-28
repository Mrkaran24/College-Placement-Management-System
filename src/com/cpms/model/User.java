
package com.cpms.model;

public class User {

    private int accountId;
    private Integer studentId;
    private String username;
    private String passwordHash;
    private String userRole;
    private boolean active;

    // Default Constructor
    public User() {
    }

    // Parameterized Constructor
    public User(int accountId, Integer studentId,
                String username, String passwordHash,
                String userRole, boolean active) {

        this.accountId = accountId;
        this.studentId = studentId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.userRole = userRole;
        this.active = active;
    }

    // Getters and Setters

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // Display User Information
    @Override
    public String toString() {
        return "User{" +
                "accountId=" + accountId +
                ", studentId=" + studentId +
                ", username='" + username + '\'' +
                ", userRole='" + userRole + '\'' +
                ", active=" + active +
                '}';
    }
}
