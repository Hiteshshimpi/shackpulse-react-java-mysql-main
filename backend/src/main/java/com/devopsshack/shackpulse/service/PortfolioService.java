// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
package com.devopsshack.shackpulse.service;

import com.devopsshack.shackpulse.model.Client;
import com.devopsshack.shackpulse.model.Project;
import com.devopsshack.shackpulse.repository.ClientRepository;
import com.devopsshack.shackpulse.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.*;

/** Portfolio numbers shown on the management dashboard. */
@Service
public class PortfolioService {

    private final ProjectRepository projects;
    private final ClientRepository clients;

    public PortfolioService(ProjectRepository projects, ClientRepository clients) {
        this.projects = projects;
        this.clients = clients;
    }

    public Map<String, Object> kpis() {
        List<Project> all = projects.findAll();
        long active = all.stream().filter(p -> p.getStatus().equals("ACTIVE")).count();
        long atRisk = all.stream().filter(p -> !p.getStatus().equals("COMPLETED") && !p.getHealth().equals("GREEN")).count();
        long overBudget = all.stream().filter(Project::isOverBudget).count();
        long budget = all.stream().mapToLong(Project::getBudget).sum();
        long spent = all.stream().mapToLong(Project::getSpent).sum();
        Map<String, Object> k = new LinkedHashMap<>();
        k.put("clients", clients.count());
        k.put("projects", all.size());
        k.put("active", active);
        k.put("atRisk", atRisk);
        k.put("overBudget", overBudget);
        k.put("totalBudget", budget);
        k.put("totalSpent", spent);
        k.put("burnPercent", budget == 0 ? 0 : Math.round(spent * 100.0 / budget));
        return k;
    }

    /** One row per client: number of projects and total contract value. */
    public List<Map<String, Object>> clientSummary() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Client c : clients.findAll()) {
            List<Project> ps = projects.findByClientIdOrderByEngagementId(c.getId());
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("client", c);
            r.put("projects", ps.size());
            r.put("active", ps.stream().filter(p -> p.getStatus().equals("ACTIVE")).count());
            r.put("contractValue", ps.stream().mapToLong(Project::getBudget).sum());
            r.put("worstHealth", ps.stream().map(Project::getHealth)
                    .max(Comparator.comparingInt(h -> List.of("GREEN", "AMBER", "RED").indexOf(h))).orElse("—"));
            rows.add(r);
        }
        rows.sort((a, b) -> Long.compare((long) b.get("contractValue"), (long) a.get("contractValue")));
        return rows;
    }
}
