# 01 - Guia de Execução

## Pré-requisitos

- Docker Engine
- Docker Compose v2
- 4 GB de memória disponíveis
- Portas `3000`, `8080`, `8180`, `19000`, `5432`, `6379` e `9092` livres

## Inicialização

Na raiz do repositório:

```bash
docker compose up --build -d
docker compose ps
```

Aguarde os serviços atingir estado saudável. Em seguida, valide:

```bash
curl --fail http://localhost:8080/actuator/health
curl --fail http://localhost:3000/
```

## Demonstração dos módulos

```bash
# Login
curl -i -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"gabriel@bolsopass.com","password":"Pass123!"}'

# Reserva
curl -i -X POST http://localhost:8080/api/v1/reservations \
  -H 'Content-Type: application/json' \
  -d '{"event_id":"00000000-0000-0000-0000-000000000001","seat_id":"A-01"}'

# Checkout exige Idempotency-Key
curl -i -X POST http://localhost:8080/api/v1/checkout \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: 11111111-1111-1111-1111-111111111111' \
  -d '{"reservation_id":"<ID_RETORNADO>","payment_method":"CREDIT_CARD","installments":1,"payment_token":"tok_visa_ok"}'
```

Substitua `<ID_RETORNADO>` pelo `reservation_id` da resposta anterior.

## Encerramento

```bash
docker compose down
```

Para apagar também os volumes persistentes:

```bash
docker compose down -v
```
