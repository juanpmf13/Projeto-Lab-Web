package com.lab.gateway.dto;

public record RespostaMessage(
        String correlationId,
        String userId,
        String resposta,
        boolean erro
) {
}
