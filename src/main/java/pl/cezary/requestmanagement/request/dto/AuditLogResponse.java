package pl.cezary.requestmanagement.request.dto;

import pl.cezary.requestmanagement.request.RequestAuditLog;
import pl.cezary.requestmanagement.request.RequestState;

import java.time.Instant;

public record AuditLogResponse(
        Long id, RequestState fromState, RequestState toState,
        String reason, String changedBy, Instant changedAt) {

    public static AuditLogResponse from(RequestAuditLog log) {
        return new AuditLogResponse(log.getId(), log.getFromState(), log.getToState(),
                log.getReason(), log.getChangedBy(), log.getChangedAt());
    }
}
