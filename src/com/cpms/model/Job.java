
package com.cpms.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;

public class Job {

    private int jobId;
    private int companyId;

    private String jobTitle;
    private String jobDescription;

    private BigDecimal minCgpa;
    private LocalDate deadline;
    private BigDecimal packageLpa;

    private String jobStatus;
    private Timestamp createdAt;

    // Default constructor
    public Job() {
    }

    // Parameterized constructor
    public Job(int jobId, int companyId,
               String jobTitle, String jobDescription,
               BigDecimal minCgpa, LocalDate deadline,
               BigDecimal packageLpa, String jobStatus,
               Timestamp createdAt) {

        this.jobId = jobId;
        this.companyId = companyId;
        this.jobTitle = jobTitle;
        this.jobDescription = jobDescription;
        this.minCgpa = minCgpa;
        this.deadline = deadline;
        this.packageLpa = packageLpa;
        this.jobStatus = jobStatus;
        this.createdAt = createdAt;
    }

    // Getters and Setters

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public BigDecimal getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(BigDecimal minCgpa) {
        this.minCgpa = minCgpa;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public BigDecimal getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(BigDecimal packageLpa) {
        this.packageLpa = packageLpa;
    }

    public String getJobStatus() {
        return jobStatus;
    }

    public void setJobStatus(String jobStatus) {
        this.jobStatus = jobStatus;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
