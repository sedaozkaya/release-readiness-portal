package com.portal.service;

import com.portal.domain.ChecklistItem;
import com.portal.domain.ChecklistStatus;
import com.portal.exception.BusinessRuleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChecklistServiceTest {

    private ChecklistService checklistService;

    @BeforeEach
    void setUp() {
        checklistService = new ChecklistService();
    }

    @Test
    void shouldRejectFailedChecklist() {
        List<ChecklistItem> checklist = List.of(
                new ChecklistItem("unit tests", ChecklistStatus.PASSED, true),
                new ChecklistItem("code review", ChecklistStatus.PASSED, true),
                new ChecklistItem("security scan", ChecklistStatus.FAILED, true)
        );

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> checklistService.validateAllPassed(checklist)
        );

        assertTrue(exception.getMessage().contains("security scan"),
                "Error message should identify the failing required checklist item");
    }

    @Test
    void shouldRejectPendingChecklist() {
        List<ChecklistItem> checklist = List.of(
                new ChecklistItem("unit tests", ChecklistStatus.PASSED, true),
                new ChecklistItem("smoke test", ChecklistStatus.PENDING, true)
        );

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> checklistService.validateAllPassed(checklist)
        );

        assertTrue(exception.getMessage().contains("smoke test"),
                "Error message should identify the pending required checklist item");
    }

    @Test
    void shouldRejectExactlyZeroChecklistItems() {
        assertThrows(
                BusinessRuleException.class,
                () -> checklistService.validateAllPassed(List.of())
        );
    }

    @Test
    void shouldRejectNullChecklist() {
        assertThrows(
                BusinessRuleException.class,
                () -> checklistService.validateAllPassed(null)
        );
    }

    @Test
    void shouldPassWhenAllRequiredItemsPassed() {
        List<ChecklistItem> checklist = List.of(
                new ChecklistItem("unit tests", ChecklistStatus.PASSED, true),
                new ChecklistItem("code review", ChecklistStatus.PASSED, true),
                new ChecklistItem("security scan", ChecklistStatus.PASSED, true)
        );

        assertDoesNotThrow(() -> checklistService.validateAllPassed(checklist));
    }

    @Test
    void shouldIgnoreOptionalFailedItem() {
        List<ChecklistItem> checklist = List.of(
                new ChecklistItem("unit tests", ChecklistStatus.PASSED, true),
                new ChecklistItem("release notes", ChecklistStatus.FAILED, false)
        );

        assertDoesNotThrow(() -> checklistService.validateAllPassed(checklist));
    }
}
