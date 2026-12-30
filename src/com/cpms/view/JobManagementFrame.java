
package com.cpms.view;

import com.cpms.dao.JobDAO;
import com.cpms.dao.CompanyDAO;
import com.cpms.model.Job;
import com.cpms.model.Company;
import com.cpms.model.User;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class JobManagementFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User user;
    private final JobDAO jobDAO = new JobDAO();
    private final CompanyDAO companyDAO = new CompanyDAO();

    private JComboBox<Company> companyComboBox;
    private JTextField jobIdField;
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField cgpaField;
    private JTextField deadlineField;
    private JTextField packageField;
    private JComboBox<String> statusComboBox;
    private JTextField searchField;

    private JTable jobTable;
    private DefaultTableModel tableModel;

    // CONSTRUCTOR
    public JobManagementFrame(User user) {

        this.user = user;

        if (!"ADMIN".equalsIgnoreCase(this.user.getUserRole())
                && !"PLACEMENT_OFFICER".equalsIgnoreCase(this.user.getUserRole())) {

            JOptionPane.showMessageDialog(
                null,
                "You are not authorized to manage jobs."
            );

            dispose();
            return;
        }

        setTitle("CPMS - Job Management");
        setSize(1150, 750);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeUI();
        loadCompanies();
        loadJobs();
    }

    // INITIALIZE GUI
    private void initializeUI() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(20, 27, 45));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel titleLabel = new JLabel("Job Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 25));
        titleLabel.setForeground(Color.WHITE);

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(12, 12));
        contentPanel.setOpaque(false);

        // JOB FORM
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBackground(new Color(35, 45, 65));

        formPanel.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(
                    new Color(100, 130, 180)
                ),
                "Job Details",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                Color.WHITE
            )
        );

        jobIdField = new JTextField();
        jobIdField.setEditable(false);

        companyComboBox = new JComboBox<>();
        titleField = new JTextField();

        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        cgpaField = new JTextField();
        deadlineField = new JTextField();
        packageField = new JTextField();

        statusComboBox = new JComboBox<>(
            new String[]{"OPEN", "CLOSED"}
        );

        addFormField(formPanel, "Job ID:", jobIdField);
        addFormField(formPanel, "Company:", companyComboBox);
        addFormField(formPanel, "Job Title:", titleField);

        addFormField(
            formPanel,
            "Description:",
            new JScrollPane(descriptionArea)
        );

        addFormField(formPanel, "Minimum CGPA:", cgpaField);
        addFormField(formPanel, "Deadline (YYYY-MM-DD):", deadlineField);
        addFormField(formPanel, "Package (LPA):", packageField);
        addFormField(formPanel, "Job Status:", statusComboBox);

        // BUTTONS
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        buttonPanel.setOpaque(false);

        JButton addButton = new JButton("Add Job");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(topPanel, BorderLayout.NORTH);

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Job:");
        searchLabel.setForeground(Color.WHITE);
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));

        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(200, 30));

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Show All");

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        // JOB TABLE
        tableModel = new DefaultTableModel(
            new String[]{
                "Job ID",
                "Company ID",
                "Job Title",
                "Description",
                "Min CGPA",
                "Deadline",
                "Package (LPA)",
                "Status"
            }, 0
        ) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jobTable = new JTable(tableModel);
        jobTable.setRowHeight(25);

        jobTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane tableScrollPane = new JScrollPane(jobTable);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setOpaque(false);

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);

        contentPanel.add(tablePanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // BUTTON EVENTS
        addButton.addActionListener(e -> addJob());
        updateButton.addActionListener(e -> updateJob());
        deleteButton.addActionListener(e -> deleteJob());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> searchJobs());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadJobs();
        });

        // TABLE ROW SELECTION
        jobTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && jobTable.getSelectedRow() != -1) {

                int row = jobTable.convertRowIndexToModel(
                    jobTable.getSelectedRow()
                );

                jobIdField.setText(
                    tableModel.getValueAt(row, 0).toString()
                );

                int companyId = Integer.parseInt(
                    tableModel.getValueAt(row, 1).toString()
                );

                selectCompany(companyId);

                titleField.setText(
                    tableModel.getValueAt(row, 2).toString()
                );

                descriptionArea.setText(
                    String.valueOf(tableModel.getValueAt(row, 3))
                );

                cgpaField.setText(
                    String.valueOf(tableModel.getValueAt(row, 4))
                );

                deadlineField.setText(
                    String.valueOf(tableModel.getValueAt(row, 5))
                );

                packageField.setText(
                    String.valueOf(tableModel.getValueAt(row, 6))
                );

                statusComboBox.setSelectedItem(
                    tableModel.getValueAt(row, 7).toString()
                );
            }
        });
    }

    // ADD FORM FIELD
    private void addFormField(
            JPanel panel, String label, JComponent component) {

        JLabel jLabel = new JLabel(label);
        jLabel.setForeground(Color.WHITE);
        jLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        panel.add(jLabel);
        panel.add(component);
    }

    // LOAD COMPANIES INTO DROPDOWN
    private void loadCompanies() {

        try {

            List<Company> companies = companyDAO.getAllCompanies();

            companyComboBox.removeAllItems();

            for (Company company : companies) {
                companyComboBox.addItem(company);
            }

            companyComboBox.setRenderer(new DefaultListCellRenderer() {

                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean isSelected,
                        boolean cellHasFocus) {

                    super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                    );

                    if (value instanceof Company) {
                        setText(
                            ((Company) value).getCompanyName()
                        );
                    }

                    return this;
                }
            });

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // SELECT COMPANY IN DROPDOWN
    private void selectCompany(int companyId) {

        for (int i = 0; i < companyComboBox.getItemCount(); i++) {

            Company company = companyComboBox.getItemAt(i);

            if (company.getCompanyId() == companyId) {
                companyComboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    // GET JOB DETAILS FROM FORM
    private Job getJobFromForm() {

        Company company =
            (Company) companyComboBox.getSelectedItem();

        if (company == null) {
            throw new IllegalArgumentException(
                "Please register and select a company first."
            );
        }

        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (title.isEmpty()) {
            throw new IllegalArgumentException(
                "Job title is required."
            );
        }

        if (title.length() > 150) {
            throw new IllegalArgumentException(
                "Job title cannot exceed 150 characters."
            );
        }

        if (deadlineField.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Please enter the application deadline."
            );
        }

        if (cgpaField.getText().trim().isEmpty()
                || packageField.getText().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Please enter minimum CGPA and package."
            );
        }

        BigDecimal cgpa;
        BigDecimal packageLpa;

        try {

            cgpa = new BigDecimal(cgpaField.getText().trim());
            packageLpa = new BigDecimal(packageField.getText().trim());

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                "CGPA and package must be valid numbers."
            );
        }

        if (cgpa.compareTo(BigDecimal.ZERO) < 0
                || cgpa.compareTo(BigDecimal.TEN) > 0) {

            throw new IllegalArgumentException(
                "CGPA must be between 0 and 10."
            );
        }

        if (packageLpa.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "Package cannot be negative."
            );
        }

        LocalDate deadline;

        try {

            deadline = LocalDate.parse(
                deadlineField.getText().trim()
            );

        } catch (Exception ex) {

            throw new IllegalArgumentException(
                "Invalid deadline. Use YYYY-MM-DD format."
            );
        }

        Job job = new Job();

        job.setCompanyId(company.getCompanyId());
        job.setJobTitle(title);
        job.setJobDescription(description);
        job.setMinCgpa(cgpa);
        job.setDeadline(deadline);
        job.setPackageLpa(packageLpa);
        job.setJobStatus(
            (String) statusComboBox.getSelectedItem()
        );

        return job;
    }

    // ADD JOB
    private void addJob() {

        try {

            Job job = getJobFromForm();

            jobDAO.addJob(job);

            JOptionPane.showMessageDialog(
                this, "Job added successfully!"
            );

            clearForm();
            loadJobs();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // UPDATE JOB
    private void updateJob() {

        try {

            if (jobIdField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "Please select a job first."
                );
            }

            Job job = getJobFromForm();

            job.setJobId(
                Integer.parseInt(jobIdField.getText().trim())
            );

            jobDAO.updateJob(job);

            JOptionPane.showMessageDialog(
                this, "Job updated successfully!"
            );

            clearForm();
            loadJobs();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // DELETE JOB
    private void deleteJob() {

        try {

            if (jobIdField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "Please select a job first."
                );
            }

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this job?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                int jobId = Integer.parseInt(
                    jobIdField.getText().trim()
                );

                jobDAO.deleteJob(jobId);

                JOptionPane.showMessageDialog(
                    this, "Job deleted successfully!"
                );

                clearForm();
                loadJobs();
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // LOAD ALL JOBS
    private void loadJobs() {

        try {
            displayJobs(jobDAO.getAllJobs());

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // SEARCH JOBS
    private void searchJobs() {

        try {

            String keyword = searchField.getText().trim();

            if (keyword.isEmpty()) {
                loadJobs();
                return;
            }

            displayJobs(jobDAO.searchJobs(keyword));

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // DISPLAY JOBS IN TABLE
    private void displayJobs(List<Job> jobs) {

        tableModel.setRowCount(0);

        for (Job job : jobs) {

            tableModel.addRow(new Object[]{
                job.getJobId(),
                job.getCompanyId(),
                job.getJobTitle(),
                job.getJobDescription(),
                job.getMinCgpa(),
                job.getDeadline(),
                job.getPackageLpa(),
                job.getJobStatus()
            });
        }
    }

    // CLEAR FORM
    private void clearForm() {

        jobIdField.setText("");
        titleField.setText("");
        descriptionArea.setText("");
        cgpaField.setText("");
        deadlineField.setText("");
        packageField.setText("");

        if (companyComboBox.getItemCount() > 0) {
            companyComboBox.setSelectedIndex(0);
        }

        statusComboBox.setSelectedIndex(0);
        jobTable.clearSelection();
    }

    // ERROR MESSAGE
    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
