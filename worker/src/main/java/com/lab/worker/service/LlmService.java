package com.lab.worker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class LlmService {

    private static final Logger log = LoggerFactory.getLogger(LlmService.class);
    private static final String SYSTEM_PROMPT =
            "Você é um tutor acadêmico de Ciência da Computação. " +
            "Responda de forma clara, didática e objetiva em português.";

    private final ChatClient chatClient;

    public LlmService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 1.5)
    )
    public String gerarResposta(String pergunta) {
        log.info("Consultando LLM via Spring AI...");
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user("Levando em conta que você é um tutor acadêmico de Ciência da Computação, " +
                      "responda de forma didática à seguinte pergunta: " + pergunta)
                .call()
                .content();
    }

    @Recover
    public String recover(Exception ex, String pergunta) {
        log.error("Falha definitiva ao consultar LLM após retries para pergunta='{}'", pergunta, ex);
        throw new LlmUnavailableException("Não foi possível obter resposta da IA no momento. Tente novamente em instantes.", ex);
    }

    public static class LlmUnavailableException extends RuntimeException {
        public LlmUnavailableException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
