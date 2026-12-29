package com.oosd.childstore.order;

import java.math.BigDecimal;

/**
 * Snapshot một dòng trong hóa đơn.
 */
public record OrderLineView(
        String productName,
        int quantity,
        BigDecimal unitPriceVnd,
        BigDecimal lineTotalVnd) {
}
