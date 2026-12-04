package pl.cezary.requestmanagement.request;

import pl.cezary.requestmanagement.request.dto.*;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@Transactional
public class RequestService {

    private final RequestRepository requests;
    private final RequestAuditLogRepository auditLog;
    private final AuditorAware<String> auditor;

    public RequestService(RequestRepository requests, RequestAuditLogRepository auditLog,
                          AuditorAware<String> auditor) {
        this.requests = requests;
        this.auditLog = auditLog;
        this.auditor = auditor;
    }

    @Transactional(readOnly = true)
    public RequestResponse get(Long id) {
        return RequestResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<RequestResponse> search(String name, RequestState state, Pageable pageable) {
        Specification<Request> spec = RequestSpecifications.nameContains(name)
                .and(RequestSpecifications.hasState(state));
        return PageResponse.from(requests.findAll(spec, pageable).map(RequestResponse::from));
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> history(Long id) {
        findOrThrow(id);
        return auditLog.findByRequestIdOrderByIdAsc(id).stream().map(AuditLogResponse::from).toList();
    }

    public RequestResponse create(CreateRequestDto dto) {
        Request saved = requests.saveAndFlush(new Request(dto.name(), dto.body()));
        audit(saved, null);
        return RequestResponse.from(saved);
    }

    public RequestResponse update(Long id, UpdateRequestDto dto) {
        Request request = findOrThrow(id);
        // Klient edytował wersję, która w międzyczasie się zmieniła -> 409
        if (!Objects.equals(request.getVersion(), dto.version())) {
            throw new ObjectOptimisticLockingFailureException(Request.class, id);
        }
        request.update(dto.name(), dto.body());
        // flush -> UPDATE ... WHERE version = ?; w odpowiedzi trafia już nowa wersja
        return RequestResponse.from(requests.saveAndFlush(request));
    }

    public RequestResponse verify(Long id) {
        return changeState(id, Request::verify);
    }

    public RequestResponse accept(Long id) {
        return changeState(id, Request::accept);
    }

    public RequestResponse publish(Long id) {
        return changeState(id, r -> r.publish(UUID.randomUUID().toString()));
    }

    public RequestResponse reject(Long id, String reason) {
        return changeState(id, r -> r.reject(reason));
    }

    public RequestResponse delete(Long id, String reason) {
        return changeState(id, r -> r.delete(reason));
    }

    private RequestResponse changeState(Long id, Consumer<Request> transition) {
        Request request = findOrThrow(id);
        RequestState from = request.getState();
        transition.accept(request);
        Request saved = requests.saveAndFlush(request);
        audit(saved, from);
        return RequestResponse.from(saved);
    }

    private void audit(Request request, RequestState from) {
        auditLog.save(new RequestAuditLog(request, from, request.getState(), request.getReason(),
                auditor.getCurrentAuditor().orElse(null), Instant.now()));
    }

    private Request findOrThrow(Long id) {
        return requests.findById(id).orElseThrow(() -> new RequestNotFoundException(id));
    }
}
