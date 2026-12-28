package com.portal.domain;

import com.portal.exception.InvalidStateTransitionException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReleaseCandidateTransitionTest {

    private ReleaseCandidate releaseIn(ReleaseStatus status) {
        return new ReleaseCandidate(UUID.randomUUID(), "payments-app", "v2.3.0", "dev-01", false, status);
    }

    @ParameterizedTest(name = "{0} -> {1} is allowed")
    @CsvSource({
            "DRAFT, READY",
            "READY, PENDING_SECOND_APPROVAL",
            "READY, APPROVED",
            "READY, REJECTED",
            "PENDING_SECOND_APPROVAL, APPROVED",
            "PENDING_SECOND_APPROVAL, REJECTED",
            "APPROVED, DEPLOYED",
            "DEPLOYED, ROLLED_BACK"
    })
    void shouldAllowDefinedTransitions(ReleaseStatus from, ReleaseStatus to) {
        ReleaseCandidate release = releaseIn(from);

        release.transitionTo(to);

        assertEquals(to, release.getStatus());
    }

    @ParameterizedTest(name = "{0} -> {1} is rejected")
    @CsvSource({
            "DRAFT, APPROVED",
            "DRAFT, DEPLOYED",
            "READY, READY",
            "READY, DEPLOYED",
            "APPROVED, ROLLED_BACK",
            "DEPLOYED, APPROVED",
            "REJECTED, READY",
            "ROLLED_BACK, DEPLOYED"
    })
    void shouldRejectUndefinedTransitions(ReleaseStatus from, ReleaseStatus to) {
        ReleaseCandidate release = releaseIn(from);

        InvalidStateTransitionException exception = assertThrows(
                InvalidStateTransitionException.class,
                () -> release.transitionTo(to)
        );

        assertEquals(from, release.getStatus(), "State must not change after a rejected transition");
        assertTrue(exception.getMessage().contains(from.name()), "Message must name the current state");
    }
}
