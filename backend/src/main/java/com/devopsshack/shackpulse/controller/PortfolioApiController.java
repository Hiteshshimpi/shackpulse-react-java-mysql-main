// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
package com.devopsshack.shackpulse.controller;

import com.devopsshack.shackpulse.model.Client;
import com.devopsshack.shackpulse.model.Milestone;
import com.devopsshack.shackpulse.model.Project;
import com.devopsshack.shackpulse.repository.ClientRepository;
import com.devopsshack.shackpulse.repository.MilestoneRepository;
import com.devopsshack.shackpulse.repository.ProjectRepository;
import com.devopsshack.shackpulse.service.PortfolioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** REST API used by the React frontend. Every path starts with /api. */
@RestController
@RequestMapping("/api")
@CrossOrigin
public class PortfolioApiController {

    static final List<String> HEALTH = List.of("GREEN", "AMBER", "RED");
    static final List<String> STATUS = List.of("PLANNED", "ACTIVE", "ON_HOLD", "COMPLETED");

    private final ProjectRepository projects;
    private final ClientRepository clients;
    private final MilestoneRepository milestones;
    private final PortfolioService portfolio;

    public PortfolioApiController(ProjectRepository projects, ClientRepository clients,
                                  MilestoneRepository milestones, PortfolioService portfolio) {
        this.projects = projects; this.clients = clients; this.milestones = milestones; this.portfolio = portfolio;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        return Map.of("kpis", portfolio.kpis(), "clients", portfolio.clientSummary());
    }

    @GetMapping("/projects")
    public List<Project> list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "") String health,
                              @RequestParam(defaultValue = "") String status) {
        return projects.search(q.trim(), health, status);
    }

    @GetMapping("/projects/{id}")
    public Map<String, Object> get(@PathVariable Long id) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("project", find(id));
        m.put("milestones", milestones.findByProjectIdOrderByDueDate(id));
        return m;
    }

    record NewProject(Long clientId, String name, String projectManager, String techStack,
                      LocalDate startDate, LocalDate endDate, Long budget, Integer teamSize) { }

    @PostMapping("/projects")
    @ResponseStatus(HttpStatus.CREATED)
    public Project create(@RequestBody NewProject req) {
        if (req.clientId() == null || req.name() == null || req.name().isBlank() || req.startDate() == null || req.endDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "client, name, start and end date are required");
        }
        Client c = clients.findById(req.clientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown client"));
        String engagementId = String.format("ENG-2026-%03d", 101 + projects.count());
        return projects.save(new Project(engagementId, req.name(), c, req.projectManager(), req.techStack(),
                req.startDate(), req.endDate(), req.budget() == null ? 0 : req.budget(), 0, 0,
                req.teamSize() == null ? 1 : req.teamSize(), "GREEN", "PLANNED"));
    }

    record StatusUpdate(String health, String status, Long spent, Integer progress) { }

    @PatchMapping("/projects/{id}")
    public Project update(@PathVariable Long id, @RequestBody StatusUpdate u) {
        Project p = find(id);
        if (u.health() != null && HEALTH.contains(u.health())) p.setHealth(u.health());
        if (u.status() != null && STATUS.contains(u.status())) p.setStatus(u.status());
        if (u.spent() != null) p.setSpent(Math.max(0, u.spent()));
        if (u.progress() != null) p.setProgress(Math.max(0, Math.min(100, u.progress())));
        return projects.save(p);
    }

    record NewMilestone(String title, LocalDate dueDate) { }

    @PostMapping("/projects/{id}/milestones")
    @ResponseStatus(HttpStatus.CREATED)
    public Milestone addMilestone(@PathVariable Long id, @RequestBody NewMilestone req) {
        if (req.title() == null || req.title().isBlank() || req.dueDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title and dueDate are required");
        }
        return milestones.save(new Milestone(find(id), req.title(), req.dueDate(), false));
    }

    @PatchMapping("/milestones/{id}/toggle")
    public Milestone toggle(@PathVariable Long id) {
        Milestone m = milestones.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        m.setDone(!m.isDone());
        return milestones.save(m);
    }

    @GetMapping("/clients")
    public List<Client> clients() { return clients.findAll(); }

    @PostMapping("/clients")
    @ResponseStatus(HttpStatus.CREATED)
    public Client addClient(@RequestBody Client c) {
        if (c.getName() == null || c.getName().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        c.setCode(String.format("CL-%03d", clients.count() + 1));
        return clients.save(c);
    }

    private Project find(Long id) {
        return projects.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }
}
