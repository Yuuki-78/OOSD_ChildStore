package com.oosd.childstore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Báo lỗi mô phỏng khi thanh toán không thành công.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PaymentSimulationException extends BusinessRuleException {

    public PaymentSimulationException() {
        super("Thanh toán mô phỏng thất bại. Vui lòng thử lại.");
    }

    public PaymentSimulationException(String message) {
        super(message);
    }
}
