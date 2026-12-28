// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
package com.devopsshack.shackpulse.repository;

import com.devopsshack.shackpulse.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("""
           SELECT p FROM Project p
           WHERE (:q = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
                          OR LOWER(p.engagementId) LIKE LOWER(CONCAT('%', :q, '%'))
                          OR LOWER(p.client.name) LIKE LOWER(CONCAT('%', :q, '%')))
             AND (:health = '' OR p.health = :health)
             AND (:status = '' OR p.status = :status)
           ORDER BY p.engagementId
           """)
    List<Project> search(@Param("q") String q, @Param("health") String health, @Param("status") String status);

    List<Project> findByClientIdOrderByEngagementId(Long clientId);

    long countByStatus(String status);
}
