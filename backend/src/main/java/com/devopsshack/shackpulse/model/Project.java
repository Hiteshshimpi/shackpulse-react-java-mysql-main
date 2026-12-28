// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
package com.devopsshack.shackpulse.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** One client engagement. Table: projects */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String engagementId;      // e.g. ENG-2026-101 (same ID clients quote in the request portal)

    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    private String projectManager;
    private String techStack;
    private LocalDate startDate;
    private LocalDate endDate;
    private long budget;              // INR
    private long spent;               // INR
    private int progress;             // 0-100 %
    private int teamSize;
    private String health = "GREEN";  // GREEN, AMBER, RED
    private String status = "ACTIVE"; // PLANNED, ACTIVE, ON_HOLD, COMPLETED

    public Project() { }

    public Project(String engagementId, String name, Client client, String projectManager, String techStack,
                   LocalDate startDate, LocalDate endDate, long budget, long spent, int progress, int teamSize,
                   String health, String status) {
        this.engagementId = engagementId; this.name = name; this.client = client; this.projectManager = projectManager;
        this.techStack = techStack; this.startDate = startDate; this.endDate = endDate; this.budget = budget;
        this.spent = spent; this.progress = progress; this.teamSize = teamSize; this.health = health; this.status = status;
    }

    /** % of budget already spent */
    public int getBurnPercent() { return budget == 0 ? 0 : (int) Math.round(spent * 100.0 / budget); }

    public boolean isOverBudget() { return spent > budget; }

    public long getDaysLeft() { return endDate == null ? 0 : ChronoUnit.DAYS.between(LocalDate.now(), endDate); }

    public Long getId() { return id; }
    public String getEngagementId() { return engagementId; }
    public void setEngagementId(String engagementId) { this.engagementId = engagementId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public String getProjectManager() { return projectManager; }
    public void setProjectManager(String projectManager) { this.projectManager = projectManager; }
    public String getTechStack() { return techStack; }
    public void setTechStack(String techStack) { this.techStack = techStack; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public long getBudget() { return budget; }
    public void setBudget(long budget) { this.budget = budget; }
    public long getSpent() { return spent; }
    public void setSpent(long spent) { this.spent = spent; }
    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
    public int getTeamSize() { return teamSize; }
    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }
    public String getHealth() { return health; }
    public void setHealth(String health) { this.health = health; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
