package com.lab.gateway.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(@NotBlank(message = "userId é obrigatório") String userId) {
}
