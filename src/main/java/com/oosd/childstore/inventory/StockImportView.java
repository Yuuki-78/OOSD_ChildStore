package com.oosd.childstore.inventory;

import java.time.LocalDateTime;

/**
 * Dữ liệu phiếu nhập dùng để hiển thị trong lịch sử.
 */
public record StockImportView(
        String importCode,
        String sku,
        String productName,
        int quantity,
        LocalDateTime importedAt,
        String importedBy,
        String note) {
}
