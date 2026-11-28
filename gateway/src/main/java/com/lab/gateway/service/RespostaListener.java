package com.lab.gateway.service;

import com.lab.gateway.dto.RespostaMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RespostaListener {

    private static final Logger log = LoggerFactory.getLogger(RespostaListener.class);
    private final SseService sseService;

    public RespostaListener(SseService sseService) {
        this.sseService = sseService;
    }

    @RabbitListener(queues = "${app.rabbitmq.respostas-queue}")
    public void onRespostaReceived(RespostaMessage payload) {
        log.info("Resposta recebida da fila para userId={}, correlationId={}",
                payload.userId(), payload.correlationId());
        sseService.sendToUser(payload);
    }
}
