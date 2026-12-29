package com.oosd.childstore.catalog;

import com.oosd.childstore.exception.DuplicateSkuException;
import com.oosd.childstore.exception.InvalidProductException;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lớp nghiệp vụ quản lý sản phẩm đồ chơi.
 */
@Service
public class ProductService {

    private final ToyCatalogRepository catalogRepository;
    private final UniqueInventoryItemRepository inventoryRepository;

    public ProductService(
            ToyCatalogRepository catalogRepository,
            UniqueInventoryItemRepository inventoryRepository) {
        this.catalogRepository = catalogRepository;
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Tạo sản phẩm và bản ghi tồn kho ban đầu trong cùng giao dịch.
     *
     * @param form dữ liệu sản phẩm
     * @return sản phẩm đã tạo
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public ToyProduct createProduct(ProductForm form) {
        validate(form);

        String normalizedSku = normalizeSku(form.getSku());
        if (catalogRepository.findBySkuIgnoreCase(normalizedSku).isPresent()) {
            throw new DuplicateSkuException(normalizedSku);
        }

        ToyProduct product = new ToyProduct(
                normalizedSku,
                form.getName().trim(),
                form.getPriceVnd(),
                form.getCategory(),
                form.getBrand().trim(),
                form.getMinAge(),
                form.getMaxAge(),
                form.getLowStockThreshold());
        applyOptionalFields(product, form);

        ToyProduct savedProduct = catalogRepository.save(product);
        UniqueInventoryItem inventoryItem =
                new UniqueInventoryItem(savedProduct, Quantity.of(form.getInitialStock()));
        inventoryRepository.save(inventoryItem);
        return savedProduct;
    }

    /**
     * Cập nhật thông tin một sản phẩm.
     *
     * @param productId mã sản phẩm
     * @param form dữ liệu mới
     * @return sản phẩm sau cập nhật
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public ToyProduct updateProduct(org.salespointframework.catalog.Product.ProductIdentifier productId,
                                    ProductForm form) {
        validate(form);

        ToyProduct product = catalogRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
        String normalizedSku = normalizeSku(form.getSku());

        Optional<ToyProduct> existing = catalogRepository.findBySkuIgnoreCase(normalizedSku);
        if (existing.isPresent() && !existing.get().getId().equals(product.getId())) {
            throw new DuplicateSkuException(normalizedSku);
        }

        product.setSku(normalizedSku);
        product.setName(form.getName().trim());
        product.setPrice(org.javamoney.moneta.Money.of(form.getPriceVnd(), "VND"));
        product.setCategory(form.getCategory());
        product.setBrand(form.getBrand().trim());
        product.setMinAge(form.getMinAge());
        product.setMaxAge(form.getMaxAge());
        product.setLowStockThreshold(form.getLowStockThreshold());
        applyOptionalFields(product, form);
        return catalogRepository.save(product);
    }

    /**
     * Ngừng kinh doanh sản phẩm bằng xóa mềm.
     *
     * @param productId mã sản phẩm
     * @return sản phẩm đã ngừng kinh doanh
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public ToyProduct discontinueProduct(org.salespointframework.catalog.Product.ProductIdentifier productId) {
        ToyProduct product = catalogRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
        product.discontinue();
        return catalogRepository.save(product);
    }

    /**
     * Kích hoạt lại một sản phẩm đã ngừng kinh doanh.
     *
     * @param productId mã sản phẩm
     * @return sản phẩm đã kích hoạt lại
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public ToyProduct reactivateProduct(org.salespointframework.catalog.Product.ProductIdentifier productId) {
        ToyProduct product = catalogRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
        product.reactivate();
        return catalogRepository.save(product);
    }

    /**
     * Lấy tất cả sản phẩm.
     *
     * @return danh sách sản phẩm
     */
    @Transactional(readOnly = true)
    public Streamable<ToyProduct> findAll() {
        return catalogRepository.findAll();
    }

    private void validate(ProductForm form) {
        if (form == null) {
            throw new InvalidProductException("Dữ liệu sản phẩm không được để trống");
        }
        if (form.getPriceVnd() == null || form.getPriceVnd().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductException("Giá sản phẩm phải lớn hơn 0");
        }
        if (form.getMinAge() == null || form.getMinAge() < 0) {
            throw new InvalidProductException("Độ tuổi tối thiểu không được âm");
        }
        if (form.getMaxAge() != null && form.getMaxAge() < form.getMinAge()) {
            throw new InvalidProductException("Độ tuổi tối thiểu không được lớn hơn độ tuổi tối đa");
        }
        if (form.getLowStockThreshold() == null || form.getLowStockThreshold() < 0) {
            throw new InvalidProductException("Ngưỡng tồn kho không được âm");
        }
        if (form.getInitialStock() == null || form.getInitialStock() < 0) {
            throw new InvalidProductException("Tồn kho ban đầu không được âm");
        }
    }

    private String normalizeSku(String sku) {
        if (sku == null) {
            throw new InvalidProductException("SKU không được để trống");
        }
        return sku.trim().toUpperCase();
    }

    private void applyOptionalFields(ToyProduct product, ProductForm form) {
        product.setMaterial(form.getMaterial());
        product.setSafetyWarning(form.getSafetyWarning());
        product.setDescription(form.getDescription());
    }
}
