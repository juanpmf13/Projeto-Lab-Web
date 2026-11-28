# Back-end Assíncrono (Gateway + RabbitMQ + Worker Spring AI + SSE + JWT)

Arquitetura desacoplada para processamento de perguntas via LLM:
- **`gateway/`**: Spring Boot Web + Spring Security (JWT) + RabbitMQ + SSE (`SseEmitter`).
- **`worker/`**: Spring Boot **sem Tomcat** (`spring.main.web-application-type: none`) + RabbitMQ + Spring AI (`ChatClient`) + Spring Retry.
- **`docker-compose.yml`**: RabbitMQ 3.13 com Management UI (`http://localhost:15672`, usuário/senha `guest`).

## Como executar

1. **Subir o RabbitMQ:**
   ```bash
   docker compose up -d
   ```

2. **Rodar o Gateway (porta `8080`):**
   ```bash
   cd gateway
   mvn spring-boot:run
   ```

3. **Rodar o Worker (sem servidor web):**
   ```bash
   cd worker
   mvn spring-boot:run
   ```
   > A chave de API já está configurada como fallback em `worker/src/main/resources/application.yml` (ou pode ser sobrescrita via variável de ambiente `AI_API_KEY`).

## Fluxo de teste (JWT + SSE + Pergunta)

1. **Gerar token JWT:**
   ```bash
   curl -X POST http://localhost:8080/api/auth/token \
     -H "Content-Type: application/json" \
     -d '{"userId": "aluno-1"}'
   ```

2. **Abrir stream SSE (em outro terminal):**
   ```bash
   curl -N -H "Authorization: Bearer SEU_TOKEN" http://localhost:8080/api/stream
   ```

3. **Enviar pergunta:**
   ```bash
   curl -X POST http://localhost:8080/api/perguntas \
     -H "Authorization: Bearer SEU_TOKEN" \
     -H "Content-Type: application/json" \
     -d '{"pergunta": "O que é escopo?"}'
   ```
