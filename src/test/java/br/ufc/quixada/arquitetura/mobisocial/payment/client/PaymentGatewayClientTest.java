package br.ufc.quixada.arquitetura.mobisocial.payment.client;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PaymentGatewayClientTest {

    private final PaymentGatewayClient client = new PaymentGatewayClient();

    @Test
    void shouldApproveSupportedPaymentMethods() {
        assertTrue(client.charge(new BigDecimal("12.50"), "PIX"));
        assertTrue(client.charge(new BigDecimal("20.00"), "CARTAO"));
        assertTrue(client.charge(new BigDecimal("5.00"), "VOUCHER_SOCIAL"));
        assertTrue(client.charge(new BigDecimal("5.00"), "UBS-2026"));
        assertTrue(client.charge(new BigDecimal("5.00"), "SOCIAL-ALUNO"));
    }

    @Test
    void shouldRejectInvalidAmountOrUnsupportedMethod() {
        assertFalse(client.charge(new BigDecimal("-5.00"), "PIX"));
        assertFalse(client.charge(null, "PIX"));
        assertFalse(client.charge(new BigDecimal("10.00"), "DINHEIRO"));
        assertFalse(client.charge(new BigDecimal("10.00"), " "));
    }

    @Test
    void shouldValidateSocialVouchers() {
        assertTrue(client.validateSocialVoucher("VOUCHER_UBS_01"));
        assertTrue(client.validateSocialVoucher("UBS-2026"));
        assertTrue(client.validateSocialVoucher("SOCIAL-ALUNO"));
        assertFalse(client.validateSocialVoucher("CUPOM-DESCONHECIDO"));
        assertFalse(client.validateSocialVoucher(""));
    }
}
