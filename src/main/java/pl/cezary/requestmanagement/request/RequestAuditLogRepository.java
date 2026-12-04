package pl.cezary.requestmanagement.request;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestAuditLogRepository extends JpaRepository<RequestAuditLog, Long> {
    List<RequestAuditLog> findByRequestIdOrderByIdAsc(Long requestId);
}
