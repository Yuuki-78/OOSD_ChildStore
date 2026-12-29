package com.oosd.childstore.sales.payment;

import java.math.BigDecimal;
import org.salespointframework.payment.PaymentMethod;

/**
 * Kết quả xử lý thanh toán mô phỏng.
 */
public record PaymentResult(
        boolean success,
        BigDecimal cashReceivedVnd,
        BigDecimal changeVnd,
        String referenceCode,
        PaymentMethod paymentMethod,
        String message) {

    public static PaymentResult success(PaymentMethod paymentMethod,
                                        String referenceCode,
                                        BigDecimal cashReceivedVnd,
                                        BigDecimal changeVnd) {
        return new PaymentResult(true, cashReceivedVnd, changeVnd,
                referenceCode, paymentMethod, null);
    }

    public static PaymentResult failure(String message) {
        return new PaymentResult(false, null, null, null, null, message);
    }
}
