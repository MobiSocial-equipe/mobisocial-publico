# Guia Passo a Passo de Execução do Projeto

[← Voltar ao README principal](../README.md) · [Produto e Fluxo](./produto.md) · [Migrations Flyway](../src/main/resources/db/migration/README.md)

---

> *Nota: Os comandos abaixo descrevem o procedimento completo de execução da infraestrutura, versionamento de banco, documentação OpenAPI/Swagger e fluxo principal em Spring Boot.*

## Pré-requisitos

- **Docker** e **Docker Compose**
- **Java JDK 17+** e **Maven** (ou `./mvnw` / `.\mvnw.cmd`)
- **Swagger UI**, **Postman**, **Insomnia** ou **cURL** (para disparar requisições HTTP aos endpoints REST)

## 1. Configurar Variáveis e Subir a Infraestrutura (RabbitMQ e PostgreSQL)

Na raiz do repositório, copie o arquivo de modelo [`.env.example`](../.env.example) para `.env`, preencha os valores do seu ambiente local (o `.env.example` contém apenas *placeholders* e o `.env` permanece ignorado pelo `.gitignore`) e inicie os containers via [`docker-compose.yml`](../docker-compose.yml):

```bash
cp .env.example .env
# Edite o arquivo .env com suas credenciais locais antes de subir os containers
docker compose up -d
```

- **RabbitMQ (AMQP):** `localhost:5672` | **Painel Web:** `http://localhost:15672`
- **PostgreSQL:** `localhost:5433` *(mapeada na 5433 do host para evitar conflito com instalações locais na 5432)*
- **JWT:** defina `JWT_SECRET` como uma chave aleatória com pelo menos 32 bytes (por exemplo, `openssl rand -base64 32`); não reutilize senhas de banco ou mensageria.

## 2. Migrations de Banco de Dados (Flyway)

Ao iniciar a aplicação, o **Flyway** aplica automaticamente as migrations versionadas de `src/main/resources/db/migration/` (iniciando pela criação dos schemas `users`, `rides`, `payments` e `notifications`).

A migration do módulo `notifications/` cria a tabela `notifications.notifications` e os índices correspondentes (posteriormente ajustada pela migration de `recipient_id` e `event_id`). Para gerar novas migrations SQL por módulo durante o desenvolvimento, use o script [`scripts/create-migration.sh`](../scripts/create-migration.sh) conforme documentado em [`src/main/resources/db/migration/README.md`](../src/main/resources/db/migration/README.md):

```bash
./scripts/create-migration.sh payments criar tabela payments
```

## 3. Executar a Aplicação Spring Boot e Testes

Na raiz do repositório, execute os testes ou inicie os serviços do MobiSocial utilizando o Maven Wrapper:

```bash
./mvnw test
./mvnw spring-boot:run
```

Os testes de `NotificationRepository` usam o PostgreSQL real configurado em `application.properties` e nas variáveis locais, sem H2 ou Testcontainers. Inicie o serviço `postgres` do Compose antes de executá-los (`docker compose up -d postgres`). O Flyway fica ativo e o Hibernate usa `ddl-auto=validate` nesses testes; cada caso sofre rollback. O teste geral de contexto também carrega os componentes RabbitMQ; para a suíte completa, use `docker compose up -d`.

Se `./mvnw` retornar `Permission denied` por falta de permissão de execução, use `bash ./mvnw test` (ou `bash ./mvnw spring-boot:run`).

## 4. Documentação Interativa (Swagger UI / OpenAPI v1)

Com a aplicação rodando na porta `8080`, todos os endpoints versionados (`/api/v1/...`) podem ser explorados e testados diretamente pelo navegador:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Contrato OpenAPI (JSON):** `http://localhost:8080/v3/api-docs`

> **Dica de autenticação no Swagger UI:** primeiro execute `POST /api/v1/users` e `POST /api/v1/auth/login`, copie o `accessToken` retornado, clique no botão **Authorize** (`bearerAuth`) no topo do Swagger UI e cole o token para testar as rotas protegidas (`/api/v1/routes`, `/api/v1/rides`, `/api/v1/users/{id}`).

## 5. Testar o Fluxo Principal via `curl` (Usuários/JWT + Rotas + Corridas + Pagamentos + Notificações)

1. **Cadastrar passageiro com perfil tarifário (`POST /api/v1/users`):**
```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ana Silva",
    "email": "ana@alu.ufc.br",
    "password": "senha-segura",
    "tariffProfile": "STUDENT"
  }'
```
O cadastro retorna um `id` UUID e nunca retorna a senha armazenada (hash BCrypt).

2. **Autenticar usuário para obter o token JWT (`POST /api/v1/auth/login`):**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "ana@alu.ufc.br",
    "password": "senha-segura"
  }'
```
Use o valor `accessToken` retornado como token Bearer. JWT requer `JWT_SECRET` com pelo menos 32 bytes, configurado no `.env`.

3. **Cadastrar uma rota urbana (`POST /api/v1/routes`):**
```bash
curl -X POST http://localhost:8080/api/v1/routes \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN_JWT>" \
  -d '{
    "driverId": "11111111-1111-1111-1111-111111111111",
    "vehicleId": "22222222-2222-2222-2222-222222222222",
    "origin": "UFC Quixadá",
    "intermediateStops": "Centro",
    "destination": "Rodoviária",
    "departureTime": "2026-12-01T18:00:00",
    "maxSeats": 4
  }'
```

4. **Agendar corrida compartilhada com JWT (`POST /api/v1/rides`):**
```bash
curl -X POST http://localhost:8080/api/v1/rides \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN_JWT>" \
  -d '{
    "passengerId": "<UUID_DO_USUARIO>",
    "routeId": "<UUID_DA_ROTA>",
    "sharedRide": true,
    "paymentMethod": "PIX"
  }'
```

Os endpoints `GET /api/v1/users/{id}` e `GET /api/v1/users/{id}/tariff-profile` exigem JWT e só permitem acesso ao próprio usuário. O perfil tarifário pode ser atualizado pelo próprio usuário com `PATCH /api/v1/users/{id}/tariff-profile` e corpo `{"tariffProfile":"STUDENT"}`.
