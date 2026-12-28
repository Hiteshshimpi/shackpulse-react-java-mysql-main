// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
// =====================================================================
//  UNIT TESTS for the Project (engagement) rules: budget burn, over-budget
//  and days left. Plain JUnit 5: no Spring, no database, no web server.
//  Maven runs every *Test class automatically in the "test" phase:
//      mvn test            (or as part of  mvn clean package)
// =====================================================================
package com.devopsshack.shackpulse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectTest {

    private static final Client CLIENT =
            new Client("CL-001", "Zenith Retail Pvt Ltd", "Retail", "Bengaluru", "Anita Sharma");

    private Project project(long budget, long spent, LocalDate endDate) {
        return new Project("ENG-2026-101", "Cloud migration", CLIENT, "Ravi Kumar", "AWS · EKS",
                LocalDate.now().minusDays(30), endDate, budget, spent, 50, 6, "GREEN", "ACTIVE");
    }

    @Test
    @DisplayName("Burn % = amount spent / budget")
    void burnPercentIsSpentDividedByBudget() {
        assertEquals(25, project(1_000_000, 250_000, null).getBurnPercent());
    }

    @Test
    @DisplayName("Burn % is 0 when the project has no budget")
    void burnPercentIsZeroWithoutBudget() {
        assertEquals(0, project(0, 5_000, null).getBurnPercent());
    }

    @Test
    @DisplayName("A project is over budget only when spent is more than budget")
    void overBudgetOnlyWhenSpentExceedsBudget() {
        assertTrue(project(100_000, 150_000, null).isOverBudget());
        assertFalse(project(100_000, 100_000, null).isOverBudget());
    }

    @Test
    @DisplayName("Days left counts down to the end date")
    void daysLeftCountsDownToEndDate() {
        assertEquals(10, project(100_000, 0, LocalDate.now().plusDays(10)).getDaysLeft());
    }

    @Test
    @DisplayName("Days left is 0 when there is no end date")
    void daysLeftIsZeroWithoutEndDate() {
        assertEquals(0, project(100_000, 0, null).getDaysLeft());
    }
}
