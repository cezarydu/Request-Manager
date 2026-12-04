package pl.cezary.requestmanagement.request.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReasonDto(@NotBlank @Size(max = 1000) String reason) {
}
