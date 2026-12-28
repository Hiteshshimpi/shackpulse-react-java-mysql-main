// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
package com.devopsshack.shackpulse.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/** A customer company we deliver projects for. Table: clients */
@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;              // e.g. CL-001

    @NotBlank private String name;
    @NotBlank private String industry;
    @NotBlank private String city;
    @NotBlank private String accountManager;

    public Client() { }

    public Client(String code, String name, String industry, String city, String accountManager) {
        this.code = code; this.name = name; this.industry = industry; this.city = city; this.accountManager = accountManager;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAccountManager() { return accountManager; }
    public void setAccountManager(String accountManager) { this.accountManager = accountManager; }
}
