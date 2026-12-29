package com.oosd.childstore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Báo lỗi khi không tìm thấy sản phẩm theo mã định danh.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ProductNotFoundException extends ResourceNotFoundException {

    public ProductNotFoundException() {
        super("Không tìm thấy sản phẩm.");
    }
}
