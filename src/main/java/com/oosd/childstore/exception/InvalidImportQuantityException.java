package com.oosd.childstore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Báo lỗi khi số lượng nhập không hợp lệ.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidImportQuantityException extends BusinessRuleException {

    public InvalidImportQuantityException() {
        super("Số lượng nhập phải lớn hơn hoặc bằng 1.");
    }
}
