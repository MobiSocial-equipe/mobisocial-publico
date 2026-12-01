package br.ufc.quixada.arquitetura.mobisocial.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.ufc.quixada.arquitetura.mobisocial.event.PaymentProcessedEvent;
import br.ufc.quixada.arquitetura.mobisocial.event.RideScheduledEvent;
import br.ufc.quixada.arquitetura.mobisocial.payment.client.PaymentGatewayClient;
import br.ufc.quixada.arquitetura.mobisocial.payment.messaging.PaymentEventPublisher;
import br.ufc.quixada.arquitetura.mobisocial.payment.model.Payment;
import br.ufc.quixada.arquitetura.mobisocial.payment.repository.PaymentRepository;
import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentGatewayClient paymentGatewayClient;

    @Mock
    private PaymentEventPublisher paymentEventPublisher;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void shouldCalculateFareForCommonIndividualRide() {
        // 4.00 + (10 * 2.00) = 24.00
        BigDecimal fare = paymentService.calculateFare(
                TariffProfile.COMMON, false, new BigDecimal("10.00"), 1);

        assertEquals(new BigDecimal("24.00"), fare);
    }

    @Test
    void shouldCalculateSharedFareWithCarpoolSplit() {
        // (4.00 + 10 * 2.00) / 4 = 6.00
        BigDecimal fare = paymentService.calculateFare(
                TariffProfile.COMMON, true, new BigDecimal("10.00"), 4);

        assertEquals(new BigDecimal("6.00"), fare);
    }

    @Test
    void shouldApplyStudentDiscountOnSharedRide() {
        // (4.00 + 10 * 2.00) / 2 = 12.00 -> 50% = 6.00
        BigDecimal fare = paymentService.calculateFare(
                TariffProfile.STUDENT, true, new BigDecimal("10.00"), 2);

        assertEquals(new BigDecimal("6.00"), fare);
    }

    @Test
    void shouldApplySocialDiscountOnIndividualRide() {
        // (4.00 + 8 * 2.00) = 20.00 -> 25% = 5.00 (75% de desconto)
        BigDecimal fare = paymentService.calculateFare(
                TariffProfile.SOCIAL, false, new BigDecimal("8.00"), 1);

        assertEquals(new BigDecimal("5.00"), fare);
    }

    @Test
    void shouldRejectNegativeDistance() {
        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.calculateFare(TariffProfile.COMMON, false, new BigDecimal("-1.00"), 1));
    }

    @Test
    void shouldProcessApprovedPaymentAndPublishEvent() {
        UUID rideId = UUID.randomUUID();
        UUID routeId = UUID.randomUUID();
        UUID passengerId = UUID.randomUUID();

        RideScheduledEvent event = RideScheduledEvent.of(
                rideId, routeId, passengerId, TariffProfile.STUDENT, true, 2, "PIX", new BigDecimal("10.00"));

        when(paymentRepository.findByRideId(rideId)).thenReturn(Optional.empty());
        when(paymentGatewayClient.charge(new BigDecimal("6.00"), "PIX")).thenReturn(true);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.processPayment(event);

        assertNotNull(result.getId());
        assertEquals(rideId, result.getRideId());
        assertEquals(passengerId, result.getPassengerId());
        assertEquals(new BigDecimal("6.00"), result.getFinalAmount());
        assertEquals(PaymentService.STATUS_APPROVED, result.getStatus());

        ArgumentCaptor<PaymentProcessedEvent> eventCaptor = ArgumentCaptor.forClass(PaymentProcessedEvent.class);
        verify(paymentEventPublisher).publishPaymentProcessed(eventCaptor.capture());

        PaymentProcessedEvent published = eventCaptor.getValue();
        assertEquals(result.getId(), published.paymentId());
        assertEquals(rideId, published.rideId());
        assertEquals(passengerId, published.passengerId());
        assertEquals(new BigDecimal("6.00"), published.finalAmount());
        assertEquals(PaymentService.STATUS_APPROVED, published.status());
    }

    @Test
    void shouldPersistDeclinedPaymentWhenGatewayRejectsCharge() {
        UUID rideId = UUID.randomUUID();
        UUID passengerId = UUID.randomUUID();

        RideScheduledEvent event = RideScheduledEvent.of(
                rideId, UUID.randomUUID(), passengerId, TariffProfile.COMMON, false, 1, "INVALIDO", new BigDecimal("5.00"));

        when(paymentRepository.findByRideId(rideId)).thenReturn(Optional.empty());
        when(paymentGatewayClient.charge(new BigDecimal("14.00"), "INVALIDO")).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.processPayment(event);

        assertEquals(PaymentService.STATUS_DECLINED, result.getStatus());
        verify(paymentEventPublisher).publishPaymentProcessed(any(PaymentProcessedEvent.class));
    }

    @Test
    void shouldIgnoreDuplicateEventForAlreadyProcessedRide() {
        UUID rideId = UUID.randomUUID();
        UUID passengerId = UUID.randomUUID();
        Payment existing = new Payment(
                UUID.randomUUID(),
                rideId,
                passengerId,
                UUID.randomUUID(),
                new BigDecimal("6.00"),
                "PIX",
                PaymentService.STATUS_APPROVED,
                LocalDateTime.now());

        RideScheduledEvent duplicateEvent = RideScheduledEvent.of(
                rideId, UUID.randomUUID(), passengerId, TariffProfile.STUDENT, true, 2, "PIX", new BigDecimal("10.00"));

        when(paymentRepository.findByRideId(rideId)).thenReturn(Optional.of(existing));

        Payment result = paymentService.processPayment(duplicateEvent);

        assertEquals(existing.getId(), result.getId());
        verify(paymentGatewayClient, never()).charge(any(), any());
        verify(paymentRepository, never()).save(any());
        verify(paymentEventPublisher, never()).publishPaymentProcessed(any());
    }

    @Test
    void shouldRejectEventWithoutPassengerId() {
        RideScheduledEvent invalidEvent = RideScheduledEvent.of(
                UUID.randomUUID(), UUID.randomUUID(), null, TariffProfile.COMMON, false, 1, "PIX", new BigDecimal("5.00"));

        assertThrows(IllegalArgumentException.class, () -> paymentService.processPayment(invalidEvent));

        verify(paymentRepository, never()).findByRideId(any());
        verify(paymentGatewayClient, never()).charge(any(), any());
        verify(paymentRepository, never()).save(any());
        verify(paymentEventPublisher, never()).publishPaymentProcessed(any());
    }

    @Test
    void shouldRejectEventWithoutPaymentMethod() {
        RideScheduledEvent nullMethodEvent = RideScheduledEvent.of(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), TariffProfile.COMMON, false, 1, null, new BigDecimal("5.00"));
        RideScheduledEvent blankMethodEvent = RideScheduledEvent.of(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), TariffProfile.COMMON, false, 1, "   ", new BigDecimal("5.00"));

        assertThrows(IllegalArgumentException.class, () -> paymentService.processPayment(nullMethodEvent));
        assertThrows(IllegalArgumentException.class, () -> paymentService.processPayment(blankMethodEvent));

        verify(paymentRepository, never()).findByRideId(any());
        verify(paymentGatewayClient, never()).charge(any(), any());
        verify(paymentRepository, never()).save(any());
        verify(paymentEventPublisher, never()).publishPaymentProcessed(any());
    }
}
