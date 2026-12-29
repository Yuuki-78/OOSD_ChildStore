package com.oosd.childstore.exception;

/**
 * Báo lỗi khi dữ liệu sản phẩm không thỏa mãn quy tắc nghiệp vụ.
 */
public class InvalidProductException extends BusinessRuleException {

    public InvalidProductException(String message) {
        super(message);
    }
}
