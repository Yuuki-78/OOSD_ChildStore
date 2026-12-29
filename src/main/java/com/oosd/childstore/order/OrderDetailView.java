package com.oosd.childstore.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Chi tiết hóa đơn bất biến cho tra cứu.
 */
public record OrderDetailView(
        String id,
        LocalDateTime createdAt,
        String status,
        String ownerName,
        String paymentMethod,
        String paymentReference,
        BigDecimal totalVnd,
        List<OrderLineView> lines) {
}
