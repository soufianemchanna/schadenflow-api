package com.sosmoch.schadenflow.claim;

import java.util.*;

public enum ClaimStatus {
    SUBMITTED,
    UNDER_REVIEW,
    VALIDATED,
    REJECTED,
    ASSIGNED,
    IN_PROGRESS,
    NEED_MORE_INFO,
    RESOLVED,
    CLOSED;

    private static final Map<ClaimStatus, Set<ClaimStatus>> ALLOWED = new EnumMap<>(ClaimStatus.class);

    static {
        ALLOWED.put(SUBMITTED, EnumSet.of(UNDER_REVIEW));
        ALLOWED.put(UNDER_REVIEW, EnumSet.of(VALIDATED, REJECTED, NEED_MORE_INFO));
        ALLOWED.put(VALIDATED, EnumSet.of(ASSIGNED));
        ALLOWED.put(ASSIGNED, EnumSet.of(IN_PROGRESS));
        ALLOWED.put(IN_PROGRESS, EnumSet.of(NEED_MORE_INFO, RESOLVED));
        ALLOWED.put(NEED_MORE_INFO, EnumSet.of(UNDER_REVIEW, IN_PROGRESS));
        ALLOWED.put(RESOLVED, EnumSet.of(CLOSED));
        ALLOWED.put(REJECTED, EnumSet.noneOf(ClaimStatus.class));
        ALLOWED.put(CLOSED, EnumSet.noneOf(ClaimStatus.class));
    }

    public boolean canTransitionTo(ClaimStatus target){
        return ALLOWED.get(this).contains(target);
    }

    public boolean isTerminal(){
        return ALLOWED.get(this).isEmpty();
    }

    public static Collection<ClaimStatus> activeStatus(){
        return List.of(
                 UNDER_REVIEW, ASSIGNED, IN_PROGRESS, NEED_MORE_INFO
        );
    }
}
