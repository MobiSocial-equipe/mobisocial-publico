# Contrato de Integração — Serviço de Notificações (Adições fora do C4)

Este documento registra os contratos e extensões esperados por [`NotificationEventListener`](../src/main/java/br/ufc/quixada/arquitetura/mobisocial/notification/messaging/NotificationEventListener.java) e [`NotificationService`](../src/main/java/br/ufc/quixada/arquitetura/mobisocial/notification/service/NotificationService.java) que complementam ou detalham o que está modelado nos diagramas C4 (`docs/c4/README.md`).

---

## 1. Contrato esperado da Entidade `Notification`

Pacote esperado: `br.ufc.quixada.arquitetura.mobisocial.notification.model.Notification` (schema `notifications` no PostgreSQL, conforme ADR-03).

Além dos atributos listados no diagrama C4 Nível 4 (`id`, `passengerId`, `rideId`, `message`, `sentAt`), o `NotificationService` pressupõe:

- **Construtor padrão público** sem argumentos (`public Notification()`), exigido pelo JPA e usado na instanciação.
- **Setters públicos:**
  - `setPassengerId(UUID passengerId)`
  - `setRideId(UUID rideId)`
  - `setMessage(String message)`
  - `setSentAt(LocalDateTime sentAt)`
- **Observação para `notifyDriver(UUID driverId, UUID rideId, String message)`:**
  - No diagrama C4, `Notification` possui apenas `passengerId` (não há `driverId` nem `recipientType`). Atualmente `notifyDriver` persiste `driverId` via `setPassengerId(driverId)`.
  - **Adição recomendada fora do C4:** caso a equipe queira distinguir passageiro e motorista no histórico do banco, renomear `passengerId` para `recipientId` (ou adicionar `driverId` / `recipientType` como enum `PASSENGER` / `DRIVER`) e ajustar a migration SQL do schema `notifications` e o método `persistNotification` em `NotificationService`.

---

## 2. Contrato esperado de `NotificationRepository`

Pacote esperado: `br.ufc.quixada.arquitetura.mobisocial.notification.repository.NotificationRepository`.

- Interface estendendo `JpaRepository<Notification, UUID>` (Spring Data JPA), garantindo o método `Notification save(Notification notification)` previsto no C4.
- **Adição recomendada fora do C4 (Idempotência — ADR-02):** adicionar método de consulta como `boolean existsByRideIdAndPassengerId(UUID rideId, UUID passengerId)` (ou armazenar `eventId` na entidade `Notification` e consultar `existsByEventId(UUID eventId)`) para evitar notificações duplicadas em caso de reentrega pelo RabbitMQ.

---

## 3. Contrato de `PaymentProcessedEvent` (Notificação automática ao Motorista)

Arquivo existente: [`PaymentProcessedEvent.java`](../src/main/java/br/ufc/quixada/arquitetura/mobisocial/event/PaymentProcessedEvent.java).

- Atualmente `PaymentProcessedEvent` contém `eventId`, `paymentId`, `rideId`, `passengerId`, `finalAmount`, `status` e `createdAt`, mas **não contém `driverId`**.
- Por conformidade com o **ADR-03** (isolamento de schemas entre serviços), `NotificationService` não consulta tabelas de `rides`. Assim, `sendConfirmation(PaymentProcessedEvent)` notifica apenas o passageiro (`notifyPassenger`), mantendo `notifyDriver(driverId, rideId, message)` disponível como método de negócio.
- **Adição recomendada fora do C4:** incluir `UUID driverId` em `RideScheduledEvent` e `PaymentProcessedEvent` (atualizando também `docs/c4/README.md` e `docs/c4/workspace.dsl`) para que `sendConfirmation(event)` possa disparar `notifyDriver(event.driverId(), event.rideId(), ...)` automaticamente.

---

## 4. Envio de E-mail via SMTP (Gmail)

Para viabilizar o envio real de notificações por e-mail via Gmail:

- **Dependência:** adicionada `spring-boot-starter-mail` no [`pom.xml`](../pom.xml).
- **Configuração:** propriedades `spring.mail.*` (`smtp.gmail.com:587` com STARTTLS) em [`application.properties`](../src/main/resources/application.properties) e variáveis `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` e `MAIL_DEFAULT_TO` em [`.env.example`](../.env.example).
  - Use uma **Senha de App** do Google (em Conta Google → Segurança → Verificação em duas etapas → Senhas de app) no campo `MAIL_PASSWORD`.
- **Comportamento atual:** como `PaymentProcessedEvent` ainda não carrega o e-mail do passageiro/motorista, `notifyPassenger` e `notifyDriver` utilizam `MAIL_DEFAULT_TO` (quando preenchido) via `JavaMailSender` e o método `sendEmail(to, subject, body)` fica disponível para envio direto assim que `passengerEmail` / `driverEmail` forem adicionados ao evento.

