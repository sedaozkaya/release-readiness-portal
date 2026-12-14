package com.portal.service;

import com.portal.domain.ChecklistItem;
import com.portal.domain.ChecklistStatus;
import com.portal.exception.BusinessRuleException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChecklistService {

    public void validateAllPassed(List<ChecklistItem> items) {
        validateChecklist(items);
    }

    private void validateChecklist(List<ChecklistItem> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessRuleException("Checklist must contain at least one item before approval.");
        }

        String incompleteItems = items.stream()
                .filter(ChecklistItem::isRequired)
                .filter(item -> item.getStatus() != ChecklistStatus.PASSED)
                .map(item -> item.getName() + " (" + item.getStatus() + ")")
                .collect(Collectors.joining(", "));

        if (!incompleteItems.isEmpty()) {
            throw new BusinessRuleException(
                    "Cannot approve release: required checklist items not passed: " + incompleteItems
            );
        }
    }
}
