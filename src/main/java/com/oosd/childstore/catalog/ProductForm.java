package com.oosd.childstore.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Dữ liệu biểu mẫu dùng để thêm hoặc cập nhật sản phẩm đồ chơi.
 */
public class ProductForm {

    @NotBlank(message = "SKU không được để trống")
    @Size(min = 3, max = 30, message = "SKU phải có từ 3 đến 30 ký tự")
    private String sku;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Size(min = 2, max = 150, message = "Tên sản phẩm phải có từ 2 đến 150 ký tự")
    private String name;

    @NotNull(message = "Giá bán không được để trống")
    @Positive(message = "Giá bán phải lớn hơn 0")
    private BigDecimal priceVnd;

    @NotNull(message = "Nhóm đồ chơi không được để trống")
    private ToyCategory category;

    @NotBlank(message = "Thương hiệu không được để trống")
    @Size(max = 80, message = "Thương hiệu không quá 80 ký tự")
    private String brand;

    @NotNull(message = "Độ tuổi tối thiểu không được để trống")
    private Integer minAge;

    private Integer maxAge;

    @NotNull(message = "Ngưỡng cảnh báo không được để trống")
    private Integer lowStockThreshold = 5;

    @NotNull(message = "Tồn kho ban đầu không được để trống")
    private Integer initialStock = 0;

    @Size(max = 100, message = "Chất liệu không quá 100 ký tự")
    private String material;

    @Size(max = 255, message = "Cảnh báo an toàn không quá 255 ký tự")
    private String safetyWarning;

    @Size(max = 1000, message = "Mô tả không quá 1000 ký tự")
    private String description;

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPriceVnd() {
        return priceVnd;
    }

    public void setPriceVnd(BigDecimal priceVnd) {
        this.priceVnd = priceVnd;
    }

    public ToyCategory getCategory() {
        return category;
    }

    public void setCategory(ToyCategory category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Integer getMinAge() {
        return minAge;
    }

    public void setMinAge(Integer minAge) {
        this.minAge = minAge;
    }

    public Integer getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(Integer maxAge) {
        this.maxAge = maxAge;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public Integer getInitialStock() {
        return initialStock;
    }

    public void setInitialStock(Integer initialStock) {
        this.initialStock = initialStock;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getSafetyWarning() {
        return safetyWarning;
    }

    public void setSafetyWarning(String safetyWarning) {
        this.safetyWarning = safetyWarning;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
