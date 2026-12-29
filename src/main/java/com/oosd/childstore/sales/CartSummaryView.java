package com.oosd.childstore.sales;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tổng quan giỏ hàng dùng cho controller và Thymeleaf.
 */
public record CartSummaryView(
        List<CartLineView> lines,
        BigDecimal totalVnd) {
}
