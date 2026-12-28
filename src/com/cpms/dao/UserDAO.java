
package com.cpms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.cpms.database.DBConnection;
import com.cpms.model.User;

public class UserDAO {

    // Find user by username
    public User findByUsername(String username)
            throws SQLException {

        String sql = """
                SELECT account_id,
                       student_id,
                       username,
                       password_hash,
                       user_role,
                       is_active
                FROM CPMS_USERS
                WHERE username = ?
                """;

        try (Connection connection =
                    DBConnection.getConnection();

             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result =
                    statement.executeQuery()) {

                if (result.next()) {

                    int accountId =
                            result.getInt("account_id");

                    int studentIdValue =
                            result.getInt("student_id");

                    Integer studentId =
                            result.wasNull()
                            ? null : studentIdValue;

                    String dbUsername =
                            result.getString("username");

                    String passwordHash =
                            result.getString("password_hash");

                    String userRole =
                            result.getString("user_role");

                    boolean active =
                            "Y".equals(
                                result.getString("is_active")
                            );

                    return new User(
                            accountId,
                            studentId,
                            dbUsername,
                            passwordHash,
                            userRole,
                            active
                    );
                }
            }
        }

        return null;
    }
}
