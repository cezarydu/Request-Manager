package pl.cezary.requestmanagement.request;

import java.util.EnumSet;
import java.util.Set;

public enum RequestState {
    CREATED, VERIFIED, ACCEPTED, PUBLISHED, REJECTED, DELETED;

    /** Jedyne miejsce definiujące dozwolone przejścia. */
    private Set<RequestState> allowedTargets() {
        return switch (this) {
            case CREATED -> EnumSet.of(VERIFIED, DELETED);
            case VERIFIED -> EnumSet.of(ACCEPTED, REJECTED);
            case ACCEPTED -> EnumSet.of(PUBLISHED, REJECTED);
            case PUBLISHED, REJECTED, DELETED -> EnumSet.noneOf(RequestState.class);
        };
    }

    public boolean canTransitionTo(RequestState target) {
        return allowedTargets().contains(target);
    }

    public boolean isEditable() {
        return this == CREATED || this == VERIFIED;
    }
}
