package com.lab.worker.service;

import com.lab.worker.dto.PerguntaMessage;
import com.lab.worker.dto.RespostaMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PerguntaListener {

    private static final Logger log = LoggerFactory.getLogger(PerguntaListener.class);

    private final LlmService llmService;
    private final RabbitTemplate rabbitTemplate;
    private final String respostasExchange;
    private final String respostasRoutingKey;

    public PerguntaListener(
            LlmService llmService,
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.respostas-exchange}") String respostasExchange,
            @Value("${app.rabbitmq.respostas-routing-key}") String respostasRoutingKey) {
        this.llmService = llmService;
        this.rabbitTemplate = rabbitTemplate;
        this.respostasExchange = respostasExchange;
        this.respostasRoutingKey = respostasRoutingKey;
    }

    @RabbitListener(queues = "${app.rabbitmq.perguntas-queue}")
    public void onPerguntaReceived(PerguntaMessage payload) {
        log.info("Pergunta recebida: correlationId={}, userId={}",
                payload.correlationId(), payload.userId());

        RespostaMessage respostaMessage;
        try {
            String resposta = llmService.gerarResposta(payload.pergunta());
            respostaMessage = new RespostaMessage(
                    payload.correlationId(),
                    payload.userId(),
                    resposta,
                    false
            );
        } catch (LlmService.LlmUnavailableException ex) {
            respostaMessage = new RespostaMessage(
                    payload.correlationId(),
                    payload.userId(),
                    ex.getMessage(),
                    true
            );
        }

        rabbitTemplate.convertAndSend(respostasExchange, respostasRoutingKey, respostaMessage);
        log.info("Resposta publicada na fila: correlationId={}, erro={}",
                respostaMessage.correlationId(), respostaMessage.erro());
    }
}
