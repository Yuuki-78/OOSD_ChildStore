package com.oosd.childstore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Báo lỗi khi số lượng sản phẩm trong giỏ không phải số nguyên dương.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidCartQuantityException extends BusinessRuleException {

    public InvalidCartQuantityException() {
        super("Số lượng trong giỏ hàng phải là số nguyên dương.");
    }

    public InvalidCartQuantityException(String message) {
        super(message);
    }
}
