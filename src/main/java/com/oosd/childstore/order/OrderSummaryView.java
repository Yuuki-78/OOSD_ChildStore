package com.oosd.childstore.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Bản tóm tắt đơn hàng cho danh sách.
 */
public record OrderSummaryView(
        String id,
        LocalDateTime createdAt,
        String status,
        BigDecimal totalVnd,
        String ownerName) {
}
