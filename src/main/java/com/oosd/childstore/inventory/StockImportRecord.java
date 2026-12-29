package com.oosd.childstore.inventory;

import com.oosd.childstore.catalog.ToyProduct;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Phiếu nhập kho bất biến, chỉ được tạo và đọc, không cho sửa hoặc xóa.
 */
@Entity
@Table(name = "stock_import_record")
public class StockImportRecord {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "import_code", nullable = false, unique = true, length = 40)
    private String importCode;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ToyProduct product;

    @Column(name = "imported_by", nullable = false, length = 100)
    private String importedBy;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "imported_at", nullable = false)
    private LocalDateTime importedAt;

    @Column(name = "note", length = 255)
    private String note;

    protected StockImportRecord() {
    }

    /**
     * Tạo một phiếu nhập mới.
     *
     * @param importCode mã phiếu duy nhất
     * @param product sản phẩm nhập kho
     * @param importedBy tài khoản thực hiện
     * @param quantity số lượng nhập
     * @param note ghi chú
     */
    public StockImportRecord(
            String importCode,
            ToyProduct product,
            String importedBy,
            int quantity,
            String note) {
        this.id = UUID.randomUUID();
        this.importCode = importCode;
        this.product = product;
        this.importedBy = importedBy;
        this.quantity = quantity;
        this.importedAt = LocalDateTime.now();
        this.note = note;
    }

    public UUID getId() {
        return id;
    }

    public String getImportCode() {
        return importCode;
    }

    public ToyProduct getProduct() {
        return product;
    }

    public String getImportedBy() {
        return importedBy;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getImportedAt() {
        return importedAt;
    }

    public String getNote() {
        return note;
    }
}
