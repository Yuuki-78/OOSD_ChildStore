package com.oosd.childstore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Báo lỗi khi thao tác được thực hiện trên sản phẩm đã ngừng kinh doanh.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class ProductDiscontinuedException extends BusinessRuleException {

    public ProductDiscontinuedException(String sku) {
        super("Sản phẩm " + sku + " đã ngừng kinh doanh.");
    }
}
