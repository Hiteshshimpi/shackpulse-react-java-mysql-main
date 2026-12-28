// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
package com.devopsshack.shackpulse.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;

/** A delivery checkpoint inside a project. Table: milestones */
@Entity
@Table(name = "milestones")
public class Milestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    private String title;
    private LocalDate dueDate;
    private boolean done;

    public Milestone() { }

    public Milestone(Project project, String title, LocalDate dueDate, boolean done) {
        this.project = project; this.title = title; this.dueDate = dueDate; this.done = done;
    }

    public boolean isOverdue() { return !done && dueDate != null && dueDate.isBefore(LocalDate.now()); }

    public Long getId() { return id; }
    public Project getProject() { return project; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}
