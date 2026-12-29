package com.oosd.childstore.inventory;

import com.oosd.childstore.catalog.ToyCategory;

/**
 * Cảnh báo tồn kho cho một sản phẩm đang kinh doanh.
 */
public record LowStockAlert(
        org.salespointframework.catalog.Product.ProductIdentifier productId,
        String sku,
        String productName,
        ToyCategory category,
        int quantity,
        int lowStockThreshold,
        AlertSeverity severity) {
}
