package com.lab.worker.dto;

public record PerguntaMessage(
        String correlationId,
        String userId,
        String pergunta
) {
}
