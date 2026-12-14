package com.portal.service;

import com.portal.domain.ChecklistItem;
import com.portal.domain.ChecklistStatus;
import com.portal.exception.BusinessRuleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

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
}
