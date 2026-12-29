package com.oosd.childstore.exception;

/**
 * Nguyên tắc chung cho các lỗi nghiệp vụ do dữ liệu đầu vào hoặc trạng thái miền vi phạm.
 */
public abstract class BusinessRuleException extends RuntimeException {

    protected BusinessRuleException(String message) {
        super(message);
    }
}
