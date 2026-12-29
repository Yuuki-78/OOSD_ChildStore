package com.oosd.childstore.catalog;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.Objects;
import javax.money.MonetaryAmount;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

/**
 * Thực thể đồ chơi mở rộng sản phẩm của Salespoint.
 */
@Entity
@Access(AccessType.PROPERTY)
public class ToyProduct extends Product {

    @Column(name = "sku", nullable = false, length = 30, unique = true)
    private String sku;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductStatus status = ProductStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private ToyCategory category;

    @Column(name = "brand", nullable = false, length = 80)
    private String brand;

    @Column(name = "min_age", nullable = false)
    private int minAge;

    @Column(name = "max_age")
    private Integer maxAge;

    @Column(name = "low_stock_threshold", nullable = false)
    private int lowStockThreshold = 5;

    @Column(name = "material", length = 100)
    private String material;

    @Column(name = "safety_warning", length = 255)
    private String safetyWarning;

    @Column(name = "description", length = 1000)
    private String description;

    /**
     * Tạo một đồ chơi mới.
     *
     * @param sku mã SKU duy nhất
     * @param name tên hiển thị
     * @param priceVnd giá bằng đồng Việt Nam
     * @param category nhóm đồ chơi
     * @param brand thương hiệu
     * @param minAge độ tuổi tối thiểu
     * @param maxAge độ tuổi tối đa, {@code null} nghĩa là không giới hạn trên
     * @param lowStockThreshold ngưỡng cảnh báo tồn kho thấp
     */
    public ToyProduct(
            String sku,
            String name,
            BigDecimal priceVnd,
            ToyCategory category,
            String brand,
            int minAge,
            Integer maxAge,
            int lowStockThreshold) {
        super(name, Money.of(priceVnd, "VND"));
        setSku(sku);
        setCategory(category);
        setBrand(brand);
        setMinAge(minAge);
        setMaxAge(maxAge);
        setLowStockThreshold(lowStockThreshold);
    }

    /**
     * Tạo thực thể rỗng để Hibernate/JPA khởi tạo.
     */
    protected ToyProduct() {
    }

    public String getSku() {
        return sku;
    }

    /**
     * Chuẩn hóa mã SKU bằng cách cắt khoảng trắng và chuyển toàn bộ thành chữ hoa.
     *
     * @param sku mã SKU cần chuẩn hóa
     */
    public void setSku(String sku) {
        this.sku = sku == null ? null : sku.trim().toUpperCase();
    }

    public ProductStatus getStatus() {
        return status;
    }

    public void setStatus(ProductStatus status) {
        this.status = status;
    }

    public ToyCategory getCategory() {
        return category;
    }

    public void setCategory(ToyCategory category) {
        this.category = Objects.requireNonNull(category, "category không được để trống");
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public int getMinAge() {
        return minAge;
    }

    public void setMinAge(int minAge) {
        this.minAge = minAge;
    }

    public Integer getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(Integer maxAge) {
        this.maxAge = maxAge;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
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

    /**
     * Trả về giá bán theo đồng Việt Nam.
     *
     * @return giá VND
     */
    public BigDecimal getPriceVnd() {
        return getPrice().getNumber().numberValue(BigDecimal.class);
    }

    /**
     * Trả về giá bán với converter JPA dành cho JavaMoney.
     *
     * @return giá bán
     */
    @Override
    @Convert(converter = MonetaryAmountConverter.class)
    public MonetaryAmount getPrice() {
        return super.getPrice();
    }

    /**
     * Kiểm tra độ tuổi nằm trong khoảng phù hợp của đồ chơi.
     *
     * @param age độ tuổi cần kiểm tra
     * @return {@code true} nếu độ tuổi nằm trong khoảng phù hợp
     */
    public boolean isSuitableForAge(int age) {
        if (age < minAge) {
            return false;
        }
        return maxAge == null || age <= maxAge;
    }

    /**
     * Trả về nhãn khoảng độ tuổi bằng tiếng Việt.
     *
     * @return chuỗi khoảng độ tuổi
     */
    public String getAgeRangeDisplay() {
        if (maxAge == null) {
            return minAge + "+ tuổi";
        }
        if (Objects.equals(minAge, maxAge)) {
            return minAge + " tuổi";
        }
        return minAge + "–" + maxAge + " tuổi";
    }

    /**
     * Chuyển sản phẩm sang trạng thái ngừng kinh doanh.
     */
    public void discontinue() {
        status = ProductStatus.DISCONTINUED;
    }

    /**
     * Kích hoạt lại sản phẩm đã ngừng kinh doanh.
     */
    public void reactivate() {
        status = ProductStatus.ACTIVE;
    }

    /**
     * Kiểm tra sản phẩm đang được kinh doanh hay không.
     *
     * @return {@code true} nếu đang kinh doanh
     */
    public boolean isActive() {
        return status == ProductStatus.ACTIVE;
    }
}
