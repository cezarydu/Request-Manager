package pl.cezary.requestmanagement.request;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(name = "request")
@EntityListeners(AuditingEntityListener.class)
public class Request {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 10000)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestState state;

    @Column(length = 1000)
    private String reason;

    @Column(name = "publication_id", unique = true, length = 36)
    private String publicationId;

    @Version
    private Long version;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Request() {
    }

    public Request(String name, String body) {
        this.name = name;
        this.body = body;
        this.state = RequestState.CREATED;
    }

    public void update(String newName, String newBody) {
        if (!state.isEditable()) {
            throw new InvalidRequestStateException(
                    "Request %d cannot be modified in state %s (allowed: CREATED, VERIFIED)".formatted(id, state));
        }
        if (newName != null) this.name = newName;
        if (newBody != null) this.body = newBody;
    }

    public void verify() {
        transitionTo(RequestState.VERIFIED);
    }

    public void accept() {
        transitionTo(RequestState.ACCEPTED);
    }

    public void publish(String publicationId) {
        transitionTo(RequestState.PUBLISHED);
        this.publicationId = publicationId;
    }

    public void reject(String reason) {
        transitionTo(RequestState.REJECTED);
        this.reason = reason;
    }

    public void delete(String reason) {
        transitionTo(RequestState.DELETED);
        this.reason = reason;
    }

    private void transitionTo(RequestState target) {
        if (!state.canTransitionTo(target)) {
            throw new InvalidRequestStateException(
                    "Cannot change state of request %d from %s to %s".formatted(id, state, target));
        }
        this.state = target;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getBody() { return body; }
    public RequestState getState() { return state; }
    public String getReason() { return reason; }
    public String getPublicationId() { return publicationId; }
    public Long getVersion() { return version; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
