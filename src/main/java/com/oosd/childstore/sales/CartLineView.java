package com.oosd.childstore.sales;

import java.math.BigDecimal;
import org.salespointframework.catalog.Product;

/**
 * Một dòng hiển thị trong giỏ hàng phiên làm việc.
 */
public record CartLineView(
        Product.ProductIdentifier productId,
        String sku,
        String name,
        int quantity,
        BigDecimal unitPriceVnd,
        BigDecimal lineTotalVnd) {
}
