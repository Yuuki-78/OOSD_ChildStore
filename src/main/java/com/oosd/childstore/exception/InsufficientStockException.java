package com.oosd.childstore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Báo lỗi khi tồn kho không đủ cho số lượng yêu cầu.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class InsufficientStockException extends BusinessRuleException {

    public InsufficientStockException(String sku, int available, int requested) {
        super("Sản phẩm " + sku + " chỉ còn " + available
                + " đơn vị, không đủ cho yêu cầu " + requested + " đơn vị.");
    }
}
