package com.oosd.childstore.inventory;

import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ProductStatus;
import org.salespointframework.catalog.Product;

/**
 * Dữ liệu tồn kho phục vụ xem danh sách và cảnh báo.
 */
public record InventoryItemView(
        Product.ProductIdentifier productId,
        String sku,
        String productName,
        ToyCategory category,
        ProductStatus status,
        int quantity,
        int lowStockThreshold,
        StockStatus stockStatus) {
}
