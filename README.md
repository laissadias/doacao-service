# Doação Service

[![CI](https://github.com/laissadias/doacao-service/actions/workflows/ci.yml/badge.svg)](https://github.com/laissadias/doacao-service/actions/workflows/ci.yml)

Front-end: [doacao-web](https://github.com/laissadias/doacao-web) · Notificações: [notificacao-service](https://github.com/laissadias/notificacao-service)

Microsserviço de doações de uma plataforma de banco de alimentos, que conecta doadores (mercados, padarias, restaurantes) a instituições que recebem os alimentos. Cada mudança no ciclo de vida de uma doação é publicada como evento no RabbitMQ e consumida pelo `notificacao-service`.

## Arquitetura
![Arquitetura do sistema](docs/arquitetura.png)

```
doacao-web (Angular) ──► doacao-service (API) ──► PostgreSQL (banco doacoes)
                               │
                               ▼ eventos (RabbitMQ)
                        notificacao-service ──► PostgreSQL (banco notificacoes)
```

Cada serviço tem o seu próprio banco, e eles se comunicam apenas por mensagens.

## Tecnologias

- Java 25 e Spring Boot 4
- Spring Data JPA e PostgreSQL
- RabbitMQ (mensageria orientada a eventos)
- Validação com Bean Validation
- Swagger / OpenAPI (springdoc)
- Testes com JUnit 5 e Mockito
- Docker e Docker Compose
- GitHub Actions (CI)

## Como executar

Pré-requisito: Docker instalado.

1. Clone os dois serviços **na mesma pasta**, lado a lado:

```bash
git clone https://github.com/laissadias/doacao-service
git clone https://github.com/laissadias/notificacao-service
```

2. Crie o arquivo de configuração a partir do modelo e, se quiser, troque as senhas:

```bash
cd doacao-service
cp .env.example .env
```

(No PowerShell: `Copy-Item .env.example .env`)

3. Suba tudo:

```bash
docker compose up --build
```

| Serviço | Endereço |
|---|---|
| API de doações (Swagger) | http://localhost:8080/swagger-ui/index.html |
| API de notificações | http://localhost:8081/notificacoes |
| Painel do RabbitMQ | http://localhost:15672 |

Para parar mantendo os dados do banco:

```bash
docker compose down
```

> O arquivo `.env` guarda as credenciais e não é versionado (está no `.gitignore`). O `.env.example` é só um modelo.

## Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| GET | `/doacoes` | Lista todas as doações |
| GET | `/doacoes/{id}` | Busca uma doação pelo id |
| POST | `/doacoes` | Cadastra uma doação |
| PUT | `/doacoes/{id}` | Atualiza uma doação |
| POST | `/doacoes/{id}/reservar` | Reserva uma doação disponível |
| POST | `/doacoes/{id}/entregar` | Marca uma doação reservada como entregue |
| DELETE | `/doacoes/{id}` | Remove uma doação |

## Eventos publicados

Exchange `doacoes.eventos` (tipo topic), com as chaves de roteamento `doacao.criada`, `doacao.reservada` e `doacao.entregue`.

## Testes

```bash 
./mvnw test
```

Os testes rodam automaticamente a cada push, pelo GitHub Actions.

## Próximos passos

- Autenticação com Keycloak
- Testes de integração
- Painel de notificações no front-end