
package com.cpms.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.cpms.dao.StudentDAO;
import com.cpms.model.Student;
import com.cpms.model.User;

public class StudentManagementFrame extends JFrame {
	private static final long serialVersionUID = 1L;
    private static final Color NAVY = new Color(25, 38, 83);
    private static final Color DARK = new Color(43, 43, 43);
    private static final Color BLUE = new Color(39, 100, 235);
    private static final Color WHITE = Color.WHITE;

    private final StudentDAO studentDAO;
    private final User user;

    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField courseField;
    private JTextField cgpaField;
    private JTextField skillsField;
    private JTextField resumeField;
    private JTextField searchField;

    private JTable studentTable;
    private DefaultTableModel tableModel;

    public StudentManagementFrame(User user) {

        this.user = user;
        this.studentDAO = new StudentDAO();

        if (user == null ||
                !("ADMIN".equals(user.getUserRole())
                || "PLACEMENT_OFFICER".equals(user.getUserRole()))) {

            JOptionPane.showMessageDialog(
                    null,
                    "You are not authorized to access Student Management."
            );
            dispose();
            return;
        }

        setTitle("CPMS - Student Management");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createUI();
        loadStudents();
    }

    private void createUI() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(DARK);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // HEADER
        JLabel heading = new JLabel(
                "STUDENT MANAGEMENT", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(WHITE);
        heading.setOpaque(true);
        heading.setBackground(NAVY);
        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // FORM
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        formPanel.setBackground(DARK);
        formPanel.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(Color.GRAY),
                        "Student Information"
                )
        );

        idField = createField();
        idField.setEditable(false);

        nameField = createField();
        emailField = createField();
        phoneField = createField();
        courseField = createField();
        cgpaField = createField();
        skillsField = createField();
        resumeField = createField();

        addFormField(formPanel, "Student ID", idField);
        addFormField(formPanel, "Full Name", nameField);
        addFormField(formPanel, "Email", emailField);
        addFormField(formPanel, "Phone", phoneField);
        addFormField(formPanel, "Course", courseField);
        addFormField(formPanel, "CGPA", cgpaField);
        addFormField(formPanel, "Skills", skillsField);
        addFormField(formPanel, "Resume Path", resumeField);

        // ACTION BUTTONS
        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        buttonPanel.setBackground(DARK);

        JButton addButton = createButton("Add Student");
        JButton updateButton = createButton("Update");
        JButton deleteButton = createButton("Delete");
        JButton clearButton = createButton("Clear");
        JButton refreshButton = createButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        // SEARCH
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(DARK);

        searchField = createField();

        JButton searchButton = createButton("Search");
        JButton showAllButton = createButton("Show All");

        JPanel searchButtons = new JPanel();
        searchButtons.setBackground(DARK);
        searchButtons.add(searchButton);
        searchButtons.add(showAllButton);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        // TABLE
        String[] columns = {
                "ID", "Name", "Email", "Phone",
                "Course", "CGPA", "Skills", "Resume Path"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(27);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        studentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));
        studentTable.setSelectionBackground(
                new Color(70, 100, 160));

        JScrollPane scrollPane = new JScrollPane(studentTable);

        // TOP SECTION
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(DARK);

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(DARK);
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadStudents());

        searchButton.addActionListener(e -> searchStudents());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadStudents();
        });

        // TABLE ROW SELECTION
        studentTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && studentTable.getSelectedRow() != -1) {

                int row = studentTable.getSelectedRow();

                idField.setText(
                        tableModel.getValueAt(row, 0).toString());
                nameField.setText(
                        tableModel.getValueAt(row, 1).toString());
                emailField.setText(
                        tableModel.getValueAt(row, 2).toString());
                phoneField.setText(
                        tableModel.getValueAt(row, 3).toString());
                courseField.setText(
                        tableModel.getValueAt(row, 4).toString());
                cgpaField.setText(
                        tableModel.getValueAt(row, 5).toString());
                skillsField.setText(
                        valueAt(row, 6));
                resumeField.setText(
                        valueAt(row, 7));
            }
        });
    }

    private JTextField createField() {

        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBackground(new Color(58, 58, 58));
        field.setForeground(WHITE);
        field.setCaretColor(WHITE);
        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.GRAY),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)
                )
        );

        return field;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setBackground(BLUE);
        button.setForeground(WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        return button;
    }

    private void addFormField(
            JPanel panel, String labelText, JTextField field) {

        JLabel label = new JLabel(labelText);
        label.setForeground(WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 12));

        panel.add(label);
        panel.add(field);
    }

    private String valueAt(int row, int column) {

        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    // ADD STUDENT
    private void addStudent() {

        try {
            Student student = getStudentFromForm();

            boolean success = studentDAO.addStudent(student);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Student added successfully!");
                clearForm();
                loadStudents();
            }

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    // UPDATE STUDENT
    private void updateStudent() {

        if (idField.getText().isEmpty()) {
            showError("Please select a student from the table.");
            return;
        }

        try {
            Student student = getStudentFromForm();
            student.setStudentId(
                    Integer.parseInt(idField.getText()));

            boolean success = studentDAO.updateStudent(student);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Student updated successfully!");
                clearForm();
                loadStudents();
            } else {
                showError("Student record not found.");
            }

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    // DELETE STUDENT
    private void deleteStudent() {

        if (idField.getText().isEmpty()) {
            showError("Please select a student first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int studentId = Integer.parseInt(idField.getText());

            boolean success = studentDAO.deleteStudent(studentId);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Student deleted successfully!");
                clearForm();
                loadStudents();
            } else {
                showError("Student record not found.");
            }

        } catch (SQLException e) {
            showError(
                    "Unable to delete this student. "
                    + "Check whether related application records exist.\n"
                    + e.getMessage()
            );
        }
    }

    // LOAD ALL STUDENTS
    private void loadStudents() {

        try {
            List<Student> students = studentDAO.getAllStudents();
            displayStudents(students);

        } catch (SQLException e) {
            showError("Unable to load students: " + e.getMessage());
        }
    }

    // SEARCH STUDENTS
    private void searchStudents() {

        String keyword = searchField.getText().trim();

        try {
            List<Student> students =
                    studentDAO.searchStudents(keyword);

            displayStudents(students);

        } catch (SQLException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    // DISPLAY STUDENTS IN TABLE
    private void displayStudents(List<Student> students) {

        tableModel.setRowCount(0);

        for (Student student : students) {

            Object[] row = {
                    student.getStudentId(),
                    student.getName(),
                    student.getEmail(),
                    student.getPhone(),
                    student.getCourse(),
                    student.getCgpa(),
                    student.getSkills(),
                    student.getResumePath()
            };

            tableModel.addRow(row);
        }
    }

    // GET DATA FROM FORM
    private Student getStudentFromForm() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String course = courseField.getText().trim();
        String skills = skillsField.getText().trim();
        String resumePath = resumeField.getText().trim();

        if (name.isEmpty() || email.isEmpty()
                || phone.isEmpty() || course.isEmpty()
                || cgpaField.getText().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please fill all required fields.");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }

        double cgpa;

        try {
            cgpa = Double.parseDouble(cgpaField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "CGPA must be a valid number.");
        }

        if (cgpa < 0 || cgpa > 10) {
            throw new IllegalArgumentException(
                    "CGPA must be between 0 and 10.");
        }

        Student student = new Student();

        student.setName(name);
        student.setEmail(email);
        student.setPhone(phone);
        student.setCourse(course);
        student.setCgpa(cgpa);
        student.setSkills(skills);
        student.setResumePath(resumePath);

        return student;
    }

    // CLEAR FORM
    private void clearForm() {

        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        courseField.setText("");
        cgpaField.setText("");
        skillsField.setText("");
        resumeField.setText("");

        studentTable.clearSelection();
        nameField.requestFocus();
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "CPMS - Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
