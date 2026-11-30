package br.ufc.quixada.arquitetura.mobisocial.payment.client;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Cliente isolado de integração HTTPS com o Gateway Externo de Pagamentos (C4 Nível 3/4, ADR 01).
 *
 * <p>Na implementação parcial da Etapa 3, simula a resposta do gateway externo para cobranças via
 * PIX, cartão e vouchers sociais, mantendo o contrato desacoplado do {@code PaymentService}.
 */
@Component
public class PaymentGatewayClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentGatewayClient.class);

    private static final Set<String> SUPPORTED_METHODS = Set.of(
            "PIX",
            "CARTAO",
            "CARTAO_CREDITO",
            "CARTAO_DEBITO",
            "CREDITO",
            "DEBITO",
            "CARD"
    );

    /**
     * Solicita a cobrança eletrônica de uma corrida no Gateway Externo de Pagamentos.
     *
     * @param amount valor final calculado após rateio e/ou tarifa social
     * @param paymentMethod método de pagamento informado (ex.: {@code PIX}, {@code CARTAO}, {@code VOUCHER_SOCIAL})
     * @return {@code true} se a cobrança foi aprovada; {@code false} caso contrário
     */
    public boolean charge(BigDecimal amount, String paymentMethod) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            LOGGER.warn("Cobrança recusada pelo gateway: valor inválido ({}).", amount);
            return false;
        }

        if (paymentMethod == null || paymentMethod.isBlank()) {
            LOGGER.warn("Cobrança recusada pelo gateway: método de pagamento não informado.");
            return false;
        }

        String normalizedMethod = paymentMethod.trim().toUpperCase(Locale.ROOT);

        if (isSocialVoucher(normalizedMethod)) {
            return validateSocialVoucher(normalizedMethod);
        }

        if (!SUPPORTED_METHODS.contains(normalizedMethod)) {
            LOGGER.warn("Cobrança recusada pelo gateway: método não suportado ({}).", normalizedMethod);
            return false;
        }

        LOGGER.info(
                "Cobrança aprovada no Gateway Externo de Pagamentos: valor=R${}, método={}.",
                amount,
                normalizedMethod);
        return true;
    }

    /**
     * Valida a elegibilidade de um voucher social (estudante/UBS) junto ao Gateway Externo.
     *
     * @param voucherCode código ou identificador do voucher social
     * @return {@code true} se o voucher for válido; {@code false} caso contrário
     */
    public boolean validateSocialVoucher(String voucherCode) {
        if (voucherCode == null || voucherCode.isBlank()) {
            LOGGER.warn("Validação de voucher recusada: código vazio.");
            return false;
        }

        String normalizedCode = voucherCode.trim().toUpperCase(Locale.ROOT);
        boolean valid = isSocialVoucher(normalizedCode);

        if (valid) {
            LOGGER.info("Voucher social validado com sucesso no Gateway Externo: código={}.", normalizedCode);
        } else {
            LOGGER.warn("Voucher social recusado no Gateway Externo: código={}.", normalizedCode);
        }
        return valid;
    }

    private boolean isSocialVoucher(String normalizedCode) {
        return normalizedCode.startsWith("VOUCHER")
                || normalizedCode.startsWith("UBS")
                || normalizedCode.startsWith("SOCIAL");
    }
}
