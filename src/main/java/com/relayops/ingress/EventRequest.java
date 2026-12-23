package com.relayops.ingress;

import jakarta.validation.constraints.NotBlank;

public record EventRequest(
        @NotBlank String eventType,
        @NotBlank String source,
        @NotBlank String eventId) {
}
