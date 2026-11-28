package com.lab.gateway.dto;

public record PerguntaMessage(
        String correlationId,
        String userId,
        String pergunta
) {
}
