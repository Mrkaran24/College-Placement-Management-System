
package com.cpms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.cpms.database.DBConnection;
import com.cpms.model.Company;

public class CompanyDAO {

    // ADD COMPANY
    public boolean addCompany(Company company) throws SQLException {

        String sql = """
                INSERT INTO COMPANIES
                (company_name, email, location)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, company.getCompanyName());
            ps.setString(2, company.getEmail());
            ps.setString(3, company.getLocation());

            return ps.executeUpdate() > 0;
        }
    }

    // VIEW ALL COMPANIES
    public List<Company> getAllCompanies() throws SQLException {

        List<Company> companies = new ArrayList<>();

        String sql = """
                SELECT company_id, company_name, email, location
                FROM COMPANIES
                ORDER BY company_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Company company = new Company(
                        rs.getInt("company_id"),
                        rs.getString("company_name"),
                        rs.getString("email"),
                        rs.getString("location")
                );

                companies.add(company);
            }
        }

        return companies;
    }

    // UPDATE COMPANY
    public boolean updateCompany(Company company) throws SQLException {

        String sql = """
                UPDATE COMPANIES
                SET company_name = ?,
                    email = ?,
                    location = ?
                WHERE company_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, company.getCompanyName());
            ps.setString(2, company.getEmail());
            ps.setString(3, company.getLocation());
            ps.setInt(4, company.getCompanyId());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE COMPANY
    public boolean deleteCompany(int companyId) throws SQLException {

        String sql = """
                DELETE FROM COMPANIES
                WHERE company_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, companyId);

            return ps.executeUpdate() > 0;
        }
    }

    // SEARCH COMPANY
    public List<Company> searchCompanies(String keyword)
            throws SQLException {

        List<Company> companies = new ArrayList<>();

        String sql = """
                SELECT company_id, company_name, email, location
                FROM COMPANIES
                WHERE LOWER(company_name) LIKE LOWER(?)
                ORDER BY company_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    companies.add(new Company(
                            rs.getInt("company_id"),
                            rs.getString("company_name"),
                            rs.getString("email"),
                            rs.getString("location")
                    ));
                }
            }
        }

        return companies;
    }
}
