package br.ufc.quixada.arquitetura.mobisocial.notification.service;

import br.ufc.quixada.arquitetura.mobisocial.event.PaymentProcessedEvent;
import br.ufc.quixada.arquitetura.mobisocial.notification.model.Notification;
import br.ufc.quixada.arquitetura.mobisocial.notification.repository.NotificationRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Serviço de negócio responsável pela formatação, emissão (e-mail SMTP) e registro de notificações de corrida e pagamento.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final String DEFAULT_SUBJECT = "MobiSocial — Confirmação de Corrida e Pagamento";

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;
    private final String mailFrom;
    private final String defaultRecipientEmail;

    public NotificationService(
            NotificationRepository notificationRepository,
            JavaMailSender mailSender,
            @Value("${mobisocial.mail.from:}") String mailFrom,
            @Value("${mobisocial.mail.default-to:}") String defaultRecipientEmail) {
        this.notificationRepository = notificationRepository;
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
        this.defaultRecipientEmail = defaultRecipientEmail;
    }

    /**
     * Formata e envia a confirmação de pagamento e corrida a partir de um {@link PaymentProcessedEvent},
     * garantindo idempotência pelo {@code eventId} (ADR 02).
     *
     * @param event evento com os dados do pagamento processado
     * @return registro persistido da notificação enviada ao passageiro
     */
    @Transactional
    public Notification sendConfirmation(PaymentProcessedEvent event) {
        Objects.requireNonNull(event, "PaymentProcessedEvent não pode ser nulo");

        if (event.eventId() != null) {
            Optional<Notification> existing = notificationRepository.findByEventId(event.eventId());
            if (existing.isPresent()) {
                log.info(
                        "Evento PaymentProcessedEvent já processado anteriormente (idempotência): eventId={}, rideId={}",
                        event.eventId(),
                        event.rideId());
                return existing.get();
            }
        }

        String message = formatConfirmationMessage(event);
        return notifyRecipient(event.passengerId(), event.rideId(), message, event.eventId(), "passageiro");
    }

    /**
     * Emite e registra uma notificação para o passageiro de uma corrida.
     *
     * @param passengerId identificador do passageiro destinatário
     * @param rideId identificador da corrida associada
     * @param message conteúdo formatado da notificação
     * @return entidade {@link Notification} persistida no banco
     */
    @Transactional
    public Notification notifyPassenger(UUID passengerId, UUID rideId, String message) {
        Objects.requireNonNull(passengerId, "passengerId não pode ser nulo");
        return notifyRecipient(passengerId, rideId, message, null, "passageiro");
    }

    /**
     * Emite e registra uma notificação para o motorista de uma corrida.
     *
     * @param driverId identificador do motorista destinatário
     * @param rideId identificador da corrida associada
     * @param message conteúdo formatado da notificação
     * @return entidade {@link Notification} persistida no banco
     */
    @Transactional
    public Notification notifyDriver(UUID driverId, UUID rideId, String message) {
        Objects.requireNonNull(driverId, "driverId não pode ser nulo");
        return notifyRecipient(driverId, rideId, message, null, "motorista");
    }

    /**
     * Envia um e-mail via SMTP (Gmail) para o endereço informado.
     *
     * @param to endereço de e-mail do destinatário
     * @param subject assunto do e-mail
     * @param body corpo da mensagem
     */
    public void sendEmail(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("Destinatário de e-mail não pode ser nulo ou vazio");
        }
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Corpo do e-mail não pode ser nulo ou vazio");
        }

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        if (mailFrom != null && !mailFrom.isBlank()) {
            mailMessage.setFrom(mailFrom);
        }
        mailMessage.setTo(to);
        mailMessage.setSubject(subject != null && !subject.isBlank() ? subject : DEFAULT_SUBJECT);
        mailMessage.setText(body);

        mailSender.send(mailMessage);
        log.info("E-mail enviado via SMTP para {}", to);
    }

    private Notification notifyRecipient(
            UUID recipientId,
            UUID rideId,
            String message,
            UUID eventId,
            String recipientLabel) {
        Objects.requireNonNull(recipientId, "recipientId não pode ser nulo");
        Objects.requireNonNull(rideId, "rideId não pode ser nulo");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message não pode ser nula ou vazia");
        }

        Notification notification = new Notification();
        notification.setEventId(eventId);
        notification.setRecipientId(recipientId);
        notification.setRideId(rideId);
        notification.setMessage(message);
        notification.setSentAt(LocalDateTime.now());

        Notification saved = notificationRepository.save(notification);

        log.info(
                "Notificação registrada para {}: notificationId={}, recipientId={}, rideId={}, eventId={}",
                recipientLabel,
                saved.getId(),
                recipientId,
                rideId,
                eventId);

        sendEmailAfterCommit(defaultRecipientEmail, DEFAULT_SUBJECT, message);
        return saved;
    }

    private void sendEmailAfterCommit(String to, String subject, String body) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendEmailSafely(to, subject, body);
                }
            });
        } else {
            sendEmailSafely(to, subject, body);
        }
    }

    private void sendEmailSafely(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            log.warn("MAIL_DEFAULT_TO não configurado; envio SMTP ignorado para esta notificação.");
            return;
        }
        try {
            sendEmail(to, subject, body);
        } catch (RuntimeException ex) {
            log.error("Falha ao enviar e-mail SMTP para {}: {}", to, ex.getMessage(), ex);
        }
    }

    private String formatConfirmationMessage(PaymentProcessedEvent event) {
        BigDecimal amount = event.finalAmount() != null ? event.finalAmount() : BigDecimal.ZERO;
        String status = event.status() != null && !event.status().isBlank() ? event.status() : "DESCONHECIDO";
        return String.format(
                "Pagamento %s para a corrida %s (pagamento %s) no valor de R$ %s.",
                status,
                event.rideId(),
                event.paymentId(),
                amount);
    }
}
