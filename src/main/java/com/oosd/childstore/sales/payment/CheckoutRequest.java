package com.oosd.childstore.sales.payment;

import java.math.BigDecimal;

/**
 * Dữ liệu thanh toán do máy trạm gửi; tổng tiền không được gửi từ client.
 */
public record CheckoutRequest(
        PaymentType paymentType,
        BigDecimal cashReceivedVnd,
        boolean simulateFail) {

    public CheckoutRequest {
        if (paymentType == null) {
            throw new IllegalArgumentException("Phương thức thanh toán không được để trống.");
        }
    }
}
