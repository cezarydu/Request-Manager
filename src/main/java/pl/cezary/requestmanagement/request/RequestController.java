package pl.cezary.requestmanagement.request;

import pl.cezary.requestmanagement.request.dto.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/requests")
public class RequestController {

    private final RequestService service;

    public RequestController(RequestService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public RequestResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    /** GET /requests?name=abc&state=CREATED&page=0&size=10&sort=id,desc */
    @GetMapping
    public PageResponse<RequestResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) RequestState state,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.search(name, state, pageable);
    }

    @PostMapping
    public ResponseEntity<RequestResponse> create(@Valid @RequestBody CreateRequestDto dto) {
        RequestResponse created = service.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}")
    public RequestResponse update(@PathVariable Long id, @Valid @RequestBody UpdateRequestDto dto) {
        return service.update(id, dto);
    }

    @PostMapping("/{id}/delete")
    public RequestResponse delete(@PathVariable Long id, @Valid @RequestBody ReasonDto dto) {
        return service.delete(id, dto.reason());
    }

    @PostMapping("/{id}/reject")
    public RequestResponse reject(@PathVariable Long id, @Valid @RequestBody ReasonDto dto) {
        return service.reject(id, dto.reason());
    }

    @PostMapping("/{id}/verify")
    public RequestResponse verify(@PathVariable Long id) {
        return service.verify(id);
    }

    @PostMapping("/{id}/accept")
    public RequestResponse accept(@PathVariable Long id) {
        return service.accept(id);
    }

    @PostMapping("/{id}/publish")
    public RequestResponse publish(@PathVariable Long id) {
        return service.publish(id);
    }

    @GetMapping("/{id}/history")
    public List<AuditLogResponse> history(@PathVariable Long id) {
        return service.history(id);
    }
}
