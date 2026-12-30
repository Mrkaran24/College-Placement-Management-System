
package com.cpms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.cpms.database.DBConnection;
import com.cpms.model.Student;

public class StudentDAO {

    // ADD STUDENT
    public boolean addStudent(Student student) throws SQLException {

        String sql = """
                INSERT INTO STUDENTS
                (full_name, email, phone, course, cgpa, skills, resume_path)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getCourse());
            ps.setDouble(5, student.getCgpa());
            ps.setString(6, student.getSkills());
            ps.setString(7, student.getResumePath());

            return ps.executeUpdate() > 0;
        }
    }

    // VIEW ALL STUDENTS
    public List<Student> getAllStudents() throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = """
                SELECT student_id, full_name, email, phone,
                       course, cgpa, skills, resume_path
                FROM STUDENTS
                ORDER BY student_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("course"),
                        rs.getDouble("cgpa"),
                        rs.getString("skills"),
                        rs.getString("resume_path")
                );

                students.add(student);
            }
        }

        return students;
    }

    // UPDATE STUDENT
    public boolean updateStudent(Student student) throws SQLException {

        String sql = """
                UPDATE STUDENTS
                SET full_name = ?,
                    email = ?,
                    phone = ?,
                    course = ?,
                    cgpa = ?,
                    skills = ?,
                    resume_path = ?
                WHERE student_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getCourse());
            ps.setDouble(5, student.getCgpa());
            ps.setString(6, student.getSkills());
            ps.setString(7, student.getResumePath());
            ps.setInt(8, student.getStudentId());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE STUDENT
    public boolean deleteStudent(int studentId) throws SQLException {

        String sql = """
                DELETE FROM STUDENTS
                WHERE student_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            return ps.executeUpdate() > 0;
        }
    }

    // SEARCH STUDENT BY NAME
    public List<Student> searchStudents(String keyword)
            throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = """
                SELECT student_id, full_name, email, phone,
                       course, cgpa, skills, resume_path
                FROM STUDENTS
                WHERE LOWER(full_name) LIKE LOWER(?)
                ORDER BY student_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    students.add(new Student(
                            rs.getInt("student_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("course"),
                            rs.getDouble("cgpa"),
                            rs.getString("skills"),
                            rs.getString("resume_path")
                    ));
                }
            }
        }

        return students;
    }
}
