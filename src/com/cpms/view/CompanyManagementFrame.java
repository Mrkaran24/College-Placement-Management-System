
package com.cpms.view;

import com.cpms.dao.CompanyDAO;
import com.cpms.model.Company;
import com.cpms.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CompanyManagementFrame extends JFrame {
	private static final long serialVersionUID = 1L;
    private final User user;
    private final CompanyDAO companyDAO = new CompanyDAO();

    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField locationField;
    private JTextField searchField;

    private JTable companyTable;
    private DefaultTableModel tableModel;

    public CompanyManagementFrame(User user) {

        this.user = user;

        if (!"ADMIN".equalsIgnoreCase(this.user.getUserRole())
                && !"PLACEMENT_OFFICER".equalsIgnoreCase(this.user.getUserRole())) {

            JOptionPane.showMessageDialog(
                    null,
                    "You are not authorized to manage companies."
            );

            dispose();
            return;
        }

        setTitle("CPMS - Company Management");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeUI();
        loadCompanies();
    }

    private void initializeUI() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(20, 27, 45));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Company Management");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        mainPanel.add(title, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setOpaque(false);

        // Company form
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 12));
        formPanel.setBackground(new Color(35, 45, 65));
        formPanel.setBorder(
            BorderFactory.createTitledBorder("Company Details")
        );

        idField = new JTextField();
        idField.setEditable(false);

        nameField = new JTextField();
        emailField = new JTextField();
        locationField = new JTextField();

        addFormField(formPanel, "Company ID:", idField);
        addFormField(formPanel, "Company Name:", nameField);
        addFormField(formPanel, "Email:", emailField);
        addFormField(formPanel, "Location:", locationField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setOpaque(false);

        JButton addButton = new JButton("Add Company");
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

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Company:");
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

        // Table
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Company Name", "Email", "Location"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        companyTable = new JTable(tableModel);
        companyTable.setRowHeight(25);
        companyTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(companyTable);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setOpaque(false);
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(tablePanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // Button actions
        addButton.addActionListener(e -> addCompany());
        updateButton.addActionListener(e -> updateCompany());
        deleteButton.addActionListener(e -> deleteCompany());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> searchCompanies());
        refreshButton.addActionListener(e -> loadCompanies());

        companyTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && companyTable.getSelectedRow() != -1) {

                int row = companyTable.getSelectedRow();

                idField.setText(
                    tableModel.getValueAt(row, 0).toString()
                );

                nameField.setText(
                    tableModel.getValueAt(row, 1).toString()
                );

                emailField.setText(
                    tableModel.getValueAt(row, 2).toString()
                );

                locationField.setText(
                    tableModel.getValueAt(row, 3).toString()
                );
            }
        });
    }

    private void addFormField(
            JPanel panel, String label, JTextField field) {

        JLabel jLabel = new JLabel(label);
        jLabel.setForeground(Color.WHITE);

        panel.add(jLabel);
        panel.add(field);
    }

    private Company getCompanyFromForm() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String location = locationField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || location.isEmpty()) {
            throw new IllegalArgumentException(
                "Please fill all company details."
            );
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                "Please enter a valid email address."
            );
        }

        Company company = new Company();

        company.setCompanyName(name);
        company.setEmail(email);
        company.setLocation(location);

        return company;
    }

    private void addCompany() {

        try {
            Company company = getCompanyFromForm();

            companyDAO.addCompany(company);

            JOptionPane.showMessageDialog(
                this, "Company added successfully!"
            );

            clearForm();
            loadCompanies();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateCompany() {

        try {
            if (idField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "Please select a company first."
                );
            }

            Company company = getCompanyFromForm();
            company.setCompanyId(
                Integer.parseInt(idField.getText().trim())
            );

            companyDAO.updateCompany(company);

            JOptionPane.showMessageDialog(
                this, "Company updated successfully!"
            );

            clearForm();
            loadCompanies();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteCompany() {

        try {
            if (idField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "Please select a company first."
                );
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this company?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {

                companyDAO.deleteCompany(
                    Integer.parseInt(idField.getText().trim())
                );

                JOptionPane.showMessageDialog(
                    this, "Company deleted successfully!"
                );

                clearForm();
                loadCompanies();
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadCompanies() {

        try {
            displayCompanies(companyDAO.getAllCompanies());

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void searchCompanies() {

        try {
            String keyword = searchField.getText().trim();

            if (keyword.isEmpty()) {
                loadCompanies();
                return;
            }

            displayCompanies(
                companyDAO.searchCompanies(keyword)
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void displayCompanies(List<Company> companies) {

        tableModel.setRowCount(0);

        for (Company company : companies) {

            tableModel.addRow(new Object[]{
                company.getCompanyId(),
                company.getCompanyName(),
                company.getEmail(),
                company.getLocation()
            });
        }
    }

    private void clearForm() {

        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        locationField.setText("");

        companyTable.clearSelection();
    }

    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
