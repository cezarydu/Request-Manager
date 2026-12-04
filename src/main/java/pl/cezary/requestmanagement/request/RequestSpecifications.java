package pl.cezary.requestmanagement.request;

import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

final class RequestSpecifications {

    private RequestSpecifications() {
    }

    /** name zawiera fragment, bez rozróżniania wielkości liter; null/blank = brak filtra. */
    static Specification<Request> nameContains(String name) {
        if (name == null || name.isBlank()) {
            return Specification.unrestricted();
        }
        String escaped = name.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + escaped + "%", '\\');
    }

    static Specification<Request> hasState(RequestState state) {
        if (state == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("state"), state);
    }
}