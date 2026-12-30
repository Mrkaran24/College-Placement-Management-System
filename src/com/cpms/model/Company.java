
package com.cpms.model;

public class Company {

    private int companyId;
    private String companyName;
    private String email;
    private String location;

    public Company() {
    }

    public Company(int companyId, String companyName,
                   String email, String location) {

        this.companyId = companyId;
        this.companyName = companyName;
        this.email = email;
        this.location = location;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
