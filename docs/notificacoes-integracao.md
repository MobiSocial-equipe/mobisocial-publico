# Contrato de Integração — Serviço de Notificações (Adições fora do C4)

Este documento registra os contratos e extensões implementados em [`NotificationEventListener`](../src/main/java/br/ufc/quixada/arquitetura/mobisocial/notification/messaging/NotificationEventListener.java), [`NotificationService`](../src/main/java/br/ufc/quixada/arquitetura/mobisocial/notification/service/NotificationService.java), [`Notification`](../src/main/java/br/ufc/quixada/arquitetura/mobisocial/notification/model/Notification.java) e [`NotificationRepository`](../src/main/java/br/ufc/quixada/arquitetura/mobisocial/notification/repository/NotificationRepository.java).

---

## 1. Ajustes na Entidade `Notification`

Pacote: `br.ufc.quixada.arquitetura.mobisocial.notification.model.Notification` (schema `notifications` no PostgreSQL, conforme ADR-03).

- **`recipientId` (`recipient_id`):** substitui `passengerId` para representar de forma neutra tanto passageiros (`notifyPassenger`) quanto motoristas (`notifyDriver`).
- **`eventId` (`event_id`, `unique = true`):** armazena o identificador único do `PaymentProcessedEvent` para impedir reenvio duplicado em caso de reentrega pelo RabbitMQ (ADR-02).

---

## 2. Ajustes em `NotificationRepository`

Pacote: `br.ufc.quixada.arquitetura.mobisocial.notification.repository.NotificationRepository`.

- **`Optional<Notification> findByEventId(UUID eventId)`:** consultado em `NotificationService.sendConfirmation` antes de enviar o e-mail e persistir um novo registro, garantindo idempotência.
- **`List<Notification> findByRecipientId(UUID recipientId)`:** atualizado de `findByPassengerId` para acompanhar o campo `recipientId`.

---

## 3. Contrato de `PaymentProcessedEvent` (Notificação automática ao Motorista)

Arquivo existente: [`PaymentProcessedEvent.java`](../src/main/java/br/ufc/quixada/arquitetura/mobisocial/event/PaymentProcessedEvent.java).

- Atualmente `PaymentProcessedEvent` contém `eventId`, `paymentId`, `rideId`, `passengerId`, `finalAmount`, `status` e `createdAt`, mas **não contém `driverId`**.
- Por conformidade com o **ADR-03** (isolamento de schemas entre serviços), `NotificationService` não consulta tabelas de `rides`. Assim, `sendConfirmation(PaymentProcessedEvent)` notifica apenas o passageiro, mantendo `notifyDriver(driverId, rideId, message)` disponível como método de negócio.
- **Adição futura recomendada:** incluir `UUID driverId` em `RideScheduledEvent` e `PaymentProcessedEvent` (atualizando os diagramas C4) para que `sendConfirmation(event)` possa disparar `notifyDriver(event.driverId(), event.rideId(), ...)` automaticamente.

---

## 4. Envio de E-mail via SMTP (Gmail)

Para viabilizar o envio real de notificações por e-mail via Gmail:

- **Dependência:** adicionada `spring-boot-starter-mail` no [`pom.xml`](../pom.xml).
- **Configuração:** propriedades `spring.mail.*` (`smtp.gmail.com:587` com STARTTLS) em [`application.properties`](../src/main/resources/application.properties) e variáveis `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` e `MAIL_DEFAULT_TO` em [`.env.example`](../.env.example).
  - Use uma **Senha de App** do Google (em Conta Google → Segurança → Verificação em duas etapas → Senhas de app) no campo `MAIL_PASSWORD`.
- **Comportamento atual:** como `PaymentProcessedEvent` ainda não carrega o e-mail do passageiro/motorista, `notifyPassenger` e `notifyDriver` utilizam `MAIL_DEFAULT_TO` (quando preenchido) via `JavaMailSender` e o método `sendEmail(to, subject, body)` fica disponível para envio direto assim que `passengerEmail` / `driverEmail` forem adicionados ao evento.
