package com.portal.exception;

import com.portal.domain.ReleaseStatus;

public class InvalidStateTransitionException extends RuntimeException {

    public InvalidStateTransitionException(ReleaseStatus current, ReleaseStatus target) {
        super("Cannot move release candidate from " + current + " to " + target + ".");
    }
}
