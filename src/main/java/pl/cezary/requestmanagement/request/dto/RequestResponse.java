package pl.cezary.requestmanagement.request.dto;

import pl.cezary.requestmanagement.request.Request;
import pl.cezary.requestmanagement.request.RequestState;

import java.time.Instant;

public record RequestResponse(
        Long id, String name, String body, RequestState state, String reason,
        String publicationId, Long version, String createdBy, Instant createdAt, Instant updatedAt) {

    public static RequestResponse from(Request r) {
        return new RequestResponse(r.getId(), r.getName(), r.getBody(), r.getState(), r.getReason(),
                r.getPublicationId(), r.getVersion(), r.getCreatedBy(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
