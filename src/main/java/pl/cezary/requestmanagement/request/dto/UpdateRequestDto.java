package pl.cezary.requestmanagement.request.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateRequestDto(
        @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") String name,
        @Size(max = 10000) @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") String body,
        @NotNull Long version) {
}
