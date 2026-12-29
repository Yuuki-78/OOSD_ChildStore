package com.oosd.childstore.exception;

/**
 * Báo lỗi khi mã SKU đã được sử dụng bởi một sản phẩm khác.
 */
public class DuplicateSkuException extends BusinessRuleException {

    public DuplicateSkuException(String sku) {
        super("Mã SKU '" + sku + "' đã tồn tại.");
    }
}
