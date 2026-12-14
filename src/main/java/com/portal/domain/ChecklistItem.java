package com.portal.domain;

public class ChecklistItem {

    private final String name;
    private final ChecklistStatus status;
    private final boolean required;

    public ChecklistItem(String name, ChecklistStatus status, boolean required) {
        this.name = name;
        this.status = status;
        this.required = required;
    }

    public String getName() {
        return name;
    }

    public ChecklistStatus getStatus() {
        return status;
    }

    public boolean isRequired() {
        return required;
    }
}
