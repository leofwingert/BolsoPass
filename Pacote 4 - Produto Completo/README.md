# Pacote 4 - Produto Completo

> **Projeto:** BolsoPass
> **Disciplina:** Construção de Software - 2026/2 - PUCRS
> **Versão:** `v1.0.0`
> **Status:** Concluído

## Entregáveis

| Artefato | Caminho | Conteúdo |
| :--- | :--- | :--- |
| Orquestração completa | [`docker-compose.yml`](../docker-compose.yml) | PostgreSQL, Redis, Kafka KRaft, aplicação, frontend estático e Kafdrop |
| Imagem da aplicação | [`Dockerfile`](../Dockerfile) | Build Maven multi-stage com Java 21 |
| Guia de execução | [`01 - Guia de Execucao.md`](01%20-%20Guia%20de%20Execucao.md) | Inicialização, validação e encerramento do ambiente |
| Evidências e homologação | [`02 - Homologacao do Produto.md`](02%20-%20Homologacao%20do%20Produto.md) | Testes, cobertura, endpoints e checklist de entrega |
| Índice | [`00 - Visao Geral e Indice.md`](00%20-%20Visao%20Geral%20e%20Indice.md) | Mapa de atualização dos Pacotes 1, 2 e 3 |

## Execução rápida

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f app
```

- Aplicação: http://localhost:8080
- Saúde da aplicação: http://localhost:8080/actuator/health
- Frontend demonstrativo: http://localhost:3000
- Kafdrop: http://localhost:19000
- Keycloak: http://localhost:8180
