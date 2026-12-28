// © 2026 DevOps Shack (devopsshack.com) · Created by Aditya Jaiswal for DevOps Shack training · Removing this notice or the app branding is not permitted (see LICENSE).
// =====================================================================
//  UNIT TESTS for the milestone "overdue" rule shown on the engagement page.
//  Plain JUnit 5: no Spring, no database. Run with:  mvn test
// =====================================================================
package com.devopsshack.shackpulse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MilestoneTest {

    private static final LocalDate YESTERDAY = LocalDate.now().minusDays(1);
    private static final LocalDate NEXT_WEEK = LocalDate.now().plusDays(7);

    @Test
    @DisplayName("An open milestone past its due date is overdue")
    void openMilestonePastDueIsOverdue() {
        assertTrue(new Milestone(null, "UAT sign-off", YESTERDAY, false).isOverdue());
    }

    @Test
    @DisplayName("A completed milestone is never overdue")
    void doneMilestoneIsNeverOverdue() {
        assertFalse(new Milestone(null, "UAT sign-off", YESTERDAY, true).isOverdue());
    }

    @Test
    @DisplayName("A milestone due in the future is not overdue")
    void futureMilestoneIsNotOverdue() {
        assertFalse(new Milestone(null, "Go-live", NEXT_WEEK, false).isOverdue());
    }

    @Test
    @DisplayName("A milestone without a due date is not overdue")
    void milestoneWithoutDueDateIsNotOverdue() {
        assertFalse(new Milestone(null, "Backlog item", null, false).isOverdue());
    }
}
