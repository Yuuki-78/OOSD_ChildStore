package com.oosd.childstore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Báo lỗi khi bộ lọc độ tuổi có giá trị không hợp lệ.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidAgeFilterException extends BusinessRuleException {

    public InvalidAgeFilterException(String message) {
        super(message);
    }
}
