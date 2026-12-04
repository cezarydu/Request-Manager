package pl.cezary.requestmanagement.request.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRequestDto(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 10000) String body) {
}
