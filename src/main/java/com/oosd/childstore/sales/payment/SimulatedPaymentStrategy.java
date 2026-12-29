package com.oosd.childstore.sales.payment;

import java.math.BigDecimal;

/**
 * Hợp đồng Strategy cho các phương thức thanh toán mô phỏng.
 */
public interface SimulatedPaymentStrategy {

    boolean supports(PaymentType paymentType);

    PaymentResult process(BigDecimal totalVnd, CheckoutRequest request);
}
