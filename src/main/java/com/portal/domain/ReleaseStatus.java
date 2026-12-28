package com.portal.domain;

public enum ReleaseStatus {
    DRAFT,
    READY,
    PENDING_SECOND_APPROVAL,
    APPROVED,
    DEPLOYED,
    ROLLED_BACK,
    REJECTED;

    public boolean canTransitionTo(ReleaseStatus target) {
        return switch (this) {
            case DRAFT -> target == READY;
            case READY -> target == PENDING_SECOND_APPROVAL || target == APPROVED || target == REJECTED;
            case PENDING_SECOND_APPROVAL -> target == APPROVED || target == REJECTED;
            case APPROVED -> target == DEPLOYED;
            case DEPLOYED -> target == ROLLED_BACK;
            default -> false;
        };
    }

}
