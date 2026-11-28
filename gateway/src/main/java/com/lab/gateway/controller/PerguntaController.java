package com.lab.gateway.controller;

import com.lab.gateway.dto.PerguntaMessage;
import com.lab.gateway.dto.PerguntaRequest;
import com.lab.gateway.service.SseService;
import jakarta.validation.Valid;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PerguntaController {

    private final RabbitTemplate rabbitTemplate;
    private final SseService sseService;
    private final String perguntasExchange;
    private final String perguntasRoutingKey;

    public PerguntaController(
            RabbitTemplate rabbitTemplate,
            SseService sseService,
            @Value("${app.rabbitmq.perguntas-exchange}") String perguntasExchange,
            @Value("${app.rabbitmq.perguntas-routing-key}") String perguntasRoutingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.sseService = sseService;
        this.perguntasExchange = perguntasExchange;
        this.perguntasRoutingKey = perguntasRoutingKey;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(Authentication authentication) {
        String userId = authentication.getName();
        return sseService.createEmitter(userId);
    }

    @PostMapping("/perguntas")
    public ResponseEntity<Map<String, String>> enviarPergunta(
            @Valid @RequestBody PerguntaRequest request,
            Authentication authentication) {

        String userId = authentication.getName();
        String correlationId = UUID.randomUUID().toString();

        PerguntaMessage message = new PerguntaMessage(correlationId, userId, request.pergunta());
        rabbitTemplate.convertAndSend(perguntasExchange, perguntasRoutingKey, message);

        return ResponseEntity.accepted().body(Map.of(
                "correlationId", correlationId,
                "status", "ENFILEIRADA"
        ));
    }
}
