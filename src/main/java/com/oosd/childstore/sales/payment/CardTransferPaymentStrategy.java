package com.oosd.childstore.sales.payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Chiến lược thanh toán thẻ/chuyển khoản mô phỏng.
 */
@Component
public class CardTransferPaymentStrategy implements SimulatedPaymentStrategy {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.BASIC_ISO_DATE;

    @Override
    public boolean supports(PaymentType paymentType) {
        return paymentType == PaymentType.CARD_TRANSFER;
    }

    @Override
    public PaymentResult process(BigDecimal totalVnd, CheckoutRequest request) {
        if (totalVnd == null || totalVnd.compareTo(BigDecimal.ZERO) <= 0) {
            return PaymentResult.failure("Tổng tiền thanh toán không hợp lệ.");
        }
        if (request.simulateFail()) {
            return PaymentResult.failure(
                    "Thanh toán thẻ/chuyển khoản mô phỏng thất bại.");
        }

        String referenceCode = "CARD-" + LocalDate.now().format(DATE_FORMAT)
                + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        CardTransferPaymentMethod paymentMethod =
                new CardTransferPaymentMethod(referenceCode);
        return PaymentResult.success(paymentMethod, referenceCode, null, null);
    }
}
