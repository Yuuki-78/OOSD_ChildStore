package com.oosd.childstore.sales.payment;

import java.math.BigDecimal;
import org.salespointframework.payment.Cash;
import org.springframework.stereotype.Component;

/**
 * Chiến lược thanh toán tiền mặt mô phỏng.
 */
@Component
public class CashPaymentStrategy implements SimulatedPaymentStrategy {

    @Override
    public boolean supports(PaymentType paymentType) {
        return paymentType == PaymentType.CASH;
    }

    @Override
    public PaymentResult process(BigDecimal totalVnd, CheckoutRequest request) {
        if (totalVnd == null || totalVnd.compareTo(BigDecimal.ZERO) < 0) {
            return PaymentResult.failure("Tổng tiền thanh toán không hợp lệ.");
        }

        BigDecimal cashReceived = request.cashReceivedVnd();
        if (cashReceived == null) {
            cashReceived = totalVnd;
        }
        cashReceived = cashReceived.setScale(0, java.math.RoundingMode.HALF_UP);

        if (cashReceived.compareTo(totalVnd) < 0) {
            BigDecimal missing = totalVnd.subtract(cashReceived).setScale(0,
                    java.math.RoundingMode.HALF_UP);
            return PaymentResult.failure(
                    "Tiền mặt còn thiếu " + formatVnd(missing) + ".");
        }

        BigDecimal change = cashReceived.subtract(totalVnd);
        return PaymentResult.success(Cash.CASH, null, cashReceived, change);
    }

    private String formatVnd(BigDecimal value) {
        java.text.DecimalFormat formatter =
                new java.text.DecimalFormat("#,##0",
                        new java.text.DecimalFormatSymbols(
                                java.util.Locale.forLanguageTag("vi-VN")));
        return formatter.format(value) + " ₫";
    }
}
