// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
package com.devopsshack.shackpulse.config;

import com.devopsshack.shackpulse.model.Client;
import com.devopsshack.shackpulse.model.Milestone;
import com.devopsshack.shackpulse.model.Project;
import com.devopsshack.shackpulse.repository.ClientRepository;
import com.devopsshack.shackpulse.repository.MilestoneRepository;
import com.devopsshack.shackpulse.repository.ProjectRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Inserts the company's clients, engagements and milestones the first time the app
 * connects to an empty database. The same clients and engagement IDs are used by
 * ShackRequest, ShackBill and ShackConsole.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ClientRepository clients;
    private final ProjectRepository projects;
    private final MilestoneRepository milestones;

    public DataSeeder(ClientRepository clients, ProjectRepository projects, MilestoneRepository milestones) {
        this.clients = clients; this.projects = projects; this.milestones = milestones;
    }

    @Override
    public void run(String... args) {
        if (clients.count() > 0) return;

        Client zenith = clients.save(new Client("CL-001", "Zenith Retail Pvt Ltd", "Retail", "Bengaluru", "Rohan Kapoor"));
        Client paywave = clients.save(new Client("CL-002", "PayWave Fintech", "Fintech", "Gurugram", "Ananya Sharma"));
        Client medisync = clients.save(new Client("CL-003", "Medisync Health", "Healthcare", "Hyderabad", "Rohan Kapoor"));
        Client orbit = clients.save(new Client("CL-004", "Orbit Logistics", "Logistics", "Pune", "Vikram Rao"));
        Client eduspark = clients.save(new Client("CL-005", "EduSpark Learning", "EdTech", "Noida", "Ananya Sharma"));
        Client bharat = clients.save(new Client("CL-006", "Bharat Telecom Labs", "Telecom", "Mumbai", "Vikram Rao"));

        Project p1 = projects.save(new Project("ENG-2026-101", "E-commerce platform migration to AWS EKS", zenith, "Neha Gupta",
                "AWS EKS, Terraform, Argo CD", d("2026-04-01"), d("2027-01-31"), 4_800_000, 3_120_000, 70, 8, "GREEN", "ACTIVE"));
        Project p2 = projects.save(new Project("ENG-2026-102", "UPI gateway SRE & observability", paywave, "Karan Mehta",
                "Kubernetes, Prometheus, Grafana, Loki", d("2026-06-15"), d("2027-03-31"), 6_500_000, 5_200_000, 55, 10, "AMBER", "ACTIVE"));
        Project p3 = projects.save(new Project("ENG-2026-103", "Azure landing zone & AKS rollout", medisync, "Meera Iyer",
                "Azure, AKS, Bicep, Azure DevOps", d("2026-08-01"), d("2027-02-28"), 3_600_000, 1_450_000, 40, 6, "GREEN", "ACTIVE"));
        Project p4 = projects.save(new Project("ENG-2026-104", "CI/CD standardisation: Jenkins to GitHub Actions", orbit, "Arjun Das",
                "GitHub Actions, Docker, SonarQube", d("2026-05-10"), d("2026-12-20"), 2_200_000, 2_460_000, 85, 5, "RED", "ACTIVE"));
        Project p5 = projects.save(new Project("ENG-2026-105", "Cloud cost optimisation & autoscaling", eduspark, "Neha Gupta",
                "AWS, Karpenter, Kubecost", d("2026-03-01"), d("2026-09-30"), 1_500_000, 1_380_000, 100, 3, "GREEN", "COMPLETED"));
        Project p6 = projects.save(new Project("ENG-2026-106", "DevSecOps pipeline rollout", bharat, "Imran Sheikh",
                "GitLab CI, Trivy, Vault, OWASP ZAP", d("2026-09-15"), d("2027-04-30"), 4_200_000, 980_000, 25, 7, "AMBER", "ACTIVE"));

        m(p1, "Terraform modules for VPC + EKS", "2026-05-15", true);
        m(p1, "Migrate catalogue & cart services", "2026-09-30", true);
        m(p1, "Payment service cut-over", "2026-12-28", false);
        m(p1, "Decommission old VMs", "2027-01-25", false);
        m(p2, "Prometheus + Grafana dashboards live", "2026-08-01", true);
        m(p2, "SLOs and alert routing agreed", "2026-10-15", true);
        m(p2, "Loki log pipeline in prod", "2026-12-10", false);
        m(p2, "Chaos testing game-day", "2027-02-15", false);
        m(p3, "Landing zone + policies", "2026-09-30", true);
        m(p3, "AKS dev & prod clusters", "2026-12-31", false);
        m(p3, "Patient portal go-live on AKS", "2027-02-20", false);
        m(p4, "Pipeline templates (Java, Node)", "2026-07-15", true);
        m(p4, "Migrate 40 repos", "2026-11-30", false);
        m(p4, "Switch off Jenkins", "2026-12-20", false);
        m(p5, "Rightsizing report", "2026-04-15", true);
        m(p5, "Karpenter + spot nodes", "2026-07-31", true);
        m(p5, "35% monthly saving signed off", "2026-09-30", true);
        m(p6, "SAST + image scanning in GitLab", "2026-11-15", true);
        m(p6, "Vault secrets migration", "2027-01-31", false);
        m(p6, "DAST in release pipeline", "2027-04-15", false);
    }

    private void m(Project p, String title, String due, boolean done) {
        milestones.save(new Milestone(p, title, d(due), done));
    }

    private static LocalDate d(String s) { return LocalDate.parse(s); }
}
