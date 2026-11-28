package com.lab.gateway.service;

import com.lab.gateway.dto.RespostaMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SseService {

    private static final Logger log = LoggerFactory.getLogger(SseService.class);
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter createEmitter(String userId) {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.put(userId, emitter);

        emitter.onCompletion(() -> emitters.remove(userId, emitter));
        emitter.onTimeout(() -> {
            emitter.complete();
            emitters.remove(userId, emitter);
        });
        emitter.onError(ex -> emitters.remove(userId, emitter));

        try {
            emitter.send(SseEmitter.event().name("connected").data("SSE conectado para userId=" + userId));
        } catch (IOException e) {
            emitters.remove(userId, emitter);
        }

        return emitter;
    }

    public void sendToUser(RespostaMessage payload) {
        SseEmitter emitter = emitters.get(payload.userId());
        if (emitter == null) {
            log.warn("Nenhum SseEmitter ativo encontrado para userId={}", payload.userId());
            return;
        }

        try {
            emitter.send(SseEmitter.event()
                    .name("resposta")
                    .id(payload.correlationId())
                    .data(payload));
        } catch (IOException e) {
            log.error("Erro ao enviar evento SSE para userId={}", payload.userId(), e);
            emitters.remove(payload.userId(), emitter);
        }
    }
}
