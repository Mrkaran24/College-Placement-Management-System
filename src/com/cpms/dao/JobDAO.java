
package com.cpms.dao;

import com.cpms.database.DBConnection;
import com.cpms.model.Job;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JobDAO {

    // 1. ADD JOB
    public void addJob(Job job) throws SQLException {

        String sql = """
            INSERT INTO JOBS (
                COMPANY_ID,
                JOB_TITLE,
                JOB_DESCRIPTION,
                MIN_CGPA,
                DEADLINE,
                PACKAGE_LPA,
                JOB_STATUS
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, job.getCompanyId());
            ps.setString(2, job.getJobTitle());
            ps.setString(3, job.getJobDescription());
            ps.setBigDecimal(4, job.getMinCgpa());

            if (job.getDeadline() != null) {
                ps.setDate(
                    5,
                    java.sql.Date.valueOf(job.getDeadline())
                );
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            ps.setBigDecimal(6, job.getPackageLpa());
            ps.setString(7, job.getJobStatus());

            ps.executeUpdate();
        }
    }

    // 2. GET ALL JOBS
    public List<Job> getAllJobs() throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = """
            SELECT JOB_ID, COMPANY_ID, JOB_TITLE,
                   JOB_DESCRIPTION, MIN_CGPA, DEADLINE,
                   PACKAGE_LPA, JOB_STATUS, CREATED_AT
            FROM JOBS
            ORDER BY JOB_ID
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                jobs.add(mapJob(rs));
            }
        }

        return jobs;
    }

    // 3. UPDATE JOB
    public void updateJob(Job job) throws SQLException {

        String sql = """
            UPDATE JOBS
            SET COMPANY_ID = ?,
                JOB_TITLE = ?,
                JOB_DESCRIPTION = ?,
                MIN_CGPA = ?,
                DEADLINE = ?,
                PACKAGE_LPA = ?,
                JOB_STATUS = ?
            WHERE JOB_ID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, job.getCompanyId());
            ps.setString(2, job.getJobTitle());
            ps.setString(3, job.getJobDescription());
            ps.setBigDecimal(4, job.getMinCgpa());

            if (job.getDeadline() != null) {
                ps.setDate(
                    5,
                    java.sql.Date.valueOf(job.getDeadline())
                );
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            ps.setBigDecimal(6, job.getPackageLpa());
            ps.setString(7, job.getJobStatus());
            ps.setInt(8, job.getJobId());

            ps.executeUpdate();
        }
    }

    // 4. DELETE JOB
    public void deleteJob(int jobId) throws SQLException {

        String sql = "DELETE FROM JOBS WHERE JOB_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, jobId);
            ps.executeUpdate();
        }
    }

    // 5. SEARCH JOBS BY TITLE
    public List<Job> searchJobs(String keyword) throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = """
            SELECT JOB_ID, COMPANY_ID, JOB_TITLE,
                   JOB_DESCRIPTION, MIN_CGPA, DEADLINE,
                   PACKAGE_LPA, JOB_STATUS, CREATED_AT
            FROM JOBS
            WHERE LOWER(JOB_TITLE) LIKE LOWER(?)
            ORDER BY JOB_ID
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    jobs.add(mapJob(rs));
                }
            }
        }

        return jobs;
    }

    // 6. MAP DATABASE RECORD TO JOB OBJECT
    private Job mapJob(ResultSet rs) throws SQLException {

        Job job = new Job();

        job.setJobId(rs.getInt("JOB_ID"));
        job.setCompanyId(rs.getInt("COMPANY_ID"));
        job.setJobTitle(rs.getString("JOB_TITLE"));
        job.setJobDescription(rs.getString("JOB_DESCRIPTION"));
        job.setMinCgpa(rs.getBigDecimal("MIN_CGPA"));

        java.sql.Date deadline = rs.getDate("DEADLINE");

        if (deadline != null) {
            job.setDeadline(deadline.toLocalDate());
        }

        job.setPackageLpa(rs.getBigDecimal("PACKAGE_LPA"));
        job.setJobStatus(rs.getString("JOB_STATUS"));
        job.setCreatedAt(rs.getTimestamp("CREATED_AT"));

        return job;
    }
}
