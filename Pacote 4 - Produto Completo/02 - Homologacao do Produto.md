# 02 - Homologação do Produto Completo

## Resultado da validação

| Verificação | Resultado |
| :--- | :--- |
| Compilação Maven com Java 21 | Aprovado |
| Testes automatizados | `29` testes, `0` falhas |
| Cobertura de domínio JaCoCo | Aprovado, acima do mínimo de 70% |
| Concorrência distribuída de reserva com Redis | 1 sucesso HTTP 201 e 99 conflitos HTTP 409 |
| Testcontainers reais | PostgreSQL, Kafka e Redis |
| Idempotência de checkout | Mesma chave retorna o mesmo pedido sem nova cobrança |
| Transactional Outbox | Evento persistido e reenviado após recuperação |
| Consumo idempotente | Reprocessamento descartado por `processed_messages` |
| Frontend demonstrativo | Disponível em `http://localhost:3000` |
| Backend e Actuator | Disponível em `http://localhost:8080` |
| Kafka UI | Disponível em `http://localhost:19000` |
| Keycloak OIDC | Disponível em `http://localhost:8180` |

## Comandos de verificação

```bash
./mvnw clean verify
docker compose config
docker compose up --build -d
docker compose ps
curl --fail http://localhost:8080/actuator/health
curl --fail http://localhost:3000/
```

## Serviços orquestrados

- `postgres`: persistência relacional.
- `redis`: cache e suporte a locks distribuídos.
- `kafka`: mensageria em modo KRaft.
- `app`: API Spring Boot da plataforma.
- `frontend`: demonstração HTML/CSS/JavaScript.
- `kafdrop`: inspeção dos tópicos Kafka.
- `keycloak`: provedor de identidade OIDC do realm `bolsopass`.
