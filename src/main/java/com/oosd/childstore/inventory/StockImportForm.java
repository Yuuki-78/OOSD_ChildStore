package com.oosd.childstore.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.salespointframework.catalog.Product;

/**
 * Dữ liệu biểu mẫu khi quản lý nhập thêm hàng.
 */
public class StockImportForm {

    @NotNull(message = "Sản phẩm không được để trống")
    private Product.ProductIdentifier productId;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng nhập phải lớn hơn hoặc bằng 1")
    private Integer quantity;

    @Size(max = 255, message = "Ghi chú không quá 255 ký tự")
    private String note;

    public Product.ProductIdentifier getProductId() {
        return productId;
    }

    public void setProductId(Product.ProductIdentifier productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
