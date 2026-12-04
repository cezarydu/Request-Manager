package pl.cezary.requestmanagement.request;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "request_audit_log")
public class RequestAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private Request request;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_state", length = 20)
    private RequestState fromState;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_state", nullable = false, length = 20)
    private RequestState toState;

    @Column(length = 1000)
    private String reason;

    @Column(name = "changed_by", length = 50)
    private String changedBy;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    protected RequestAuditLog() {
    }

    public RequestAuditLog(Request request, RequestState fromState, RequestState toState,
                           String reason, String changedBy, Instant changedAt) {
        this.request = request;
        this.fromState = fromState;
        this.toState = toState;
        this.reason = reason;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public Long getId() { return id; }
    public RequestState getFromState() { return fromState; }
    public RequestState getToState() { return toState; }
    public String getReason() { return reason; }
    public String getChangedBy() { return changedBy; }
    public Instant getChangedAt() { return changedAt; }
}
