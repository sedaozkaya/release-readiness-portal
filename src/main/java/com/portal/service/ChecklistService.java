package com.portal.service;

import com.portal.domain.ChecklistItem;
import com.portal.domain.ChecklistStatus;
import com.portal.exception.BusinessRuleException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChecklistService {

    public void validateAllPassed(List<ChecklistItem> items) {
        for (ChecklistItem item : items) {
            if (item.isRequired() && item.getStatus() != ChecklistStatus.PASSED) {
                throw new BusinessRuleException(
                        "Required checklist item '" + item.getName() + "' is " + item.getStatus()
                );
            }
        }
    }
}
