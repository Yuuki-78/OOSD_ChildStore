package com.oosd.childstore.catalog;

import com.oosd.childstore.exception.DuplicateSkuException;
import com.oosd.childstore.exception.InvalidProductException;
import com.oosd.childstore.exception.InvalidAgeFilterException;
import com.oosd.childstore.exception.ProductNotFoundException;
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
                .orElseThrow(ProductNotFoundException::new);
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
                .orElseThrow(ProductNotFoundException::new);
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
                .orElseThrow(ProductNotFoundException::new);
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

    /**
     * Tìm kiếm và lọc sản phẩm đang kinh doanh theo điều kiện kết hợp AND.
     *
     * @param filter bộ tiêu chí lọc
     * @return danh sách sản phẩm phù hợp
     */
    @Transactional(readOnly = true)
    public java.util.List<ToyProduct> searchActiveProducts(ToyFilter filter) {
        ToyFilter criteria = filter == null ? new ToyFilter() : filter;
        validateAgeFilter(criteria);

        java.util.List<ToyProduct> result = new java.util.ArrayList<>();
        for (ToyProduct product : catalogRepository.findByStatus(ProductStatus.ACTIVE)) {
            if (!matchesKeyword(product, criteria.getKeyword())) {
                continue;
            }
            if (criteria.getCategory() != null && product.getCategory() != criteria.getCategory()) {
                continue;
            }
            if (criteria.getBrand() != null
                    && !criteria.getBrand().trim().isEmpty()
                    && !product.getBrand().equalsIgnoreCase(criteria.getBrand().trim())) {
                continue;
            }
            if (criteria.getTargetAge() != null
                    && !product.isSuitableForAge(criteria.getTargetAge())) {
                continue;
            }
            if (!matchesAgeRange(product, criteria.getFilterMinAge(), criteria.getFilterMaxAge())) {
                continue;
            }
            result.add(product);
        }
        return result;
    }

    /**
     * Chuyển thực thể sản phẩm sang dữ liệu xem danh mục.
     *
     * @param product sản phẩm
     * @return dữ liệu xem danh mục
     */
    public CatalogProductView toCatalogView(ToyProduct product) {
        return new CatalogProductView(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getPriceVnd(),
                product.getCategory(),
                product.getBrand(),
                product.getMinAge(),
                product.getMaxAge(),
                product.getAgeRangeDisplay(),
                product.getMaterial(),
                product.getSafetyWarning(),
                product.getDescription());
    }

    private void validateAgeFilter(ToyFilter filter) {
        if (filter.getTargetAge() != null && filter.getTargetAge() < 0) {
            throw new InvalidAgeFilterException("Độ tuổi mục tiêu không được âm");
        }
        if (filter.getFilterMinAge() != null && filter.getFilterMinAge() < 0) {
            throw new InvalidAgeFilterException("Độ tuổi tối thiểu lọc không được âm");
        }
        if (filter.getFilterMaxAge() != null && filter.getFilterMaxAge() < 0) {
            throw new InvalidAgeFilterException("Độ tuổi tối đa lọc không được âm");
        }
        if (filter.getFilterMinAge() != null
                && filter.getFilterMaxAge() != null
                && filter.getFilterMinAge() > filter.getFilterMaxAge()) {
            throw new InvalidAgeFilterException(
                    "Độ tuổi tối thiểu lọc không được lớn hơn độ tuổi tối đa");
        }
    }

    private boolean matchesKeyword(ToyProduct product, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        String normalized = keyword.trim().toLowerCase();
        return product.getName().toLowerCase().contains(normalized)
                || product.getSku().toLowerCase().contains(normalized);
    }

    private boolean matchesAgeRange(ToyProduct product, Integer minAge, Integer maxAge) {
        if (minAge == null && maxAge == null) {
            return true;
        }

        int productMin = product.getMinAge();
        int productMax = product.getMaxAge() == null
                ? Integer.MAX_VALUE
                : product.getMaxAge();
        int requestedMin = minAge == null ? 0 : minAge;
        int requestedMax = maxAge == null ? Integer.MAX_VALUE : maxAge;
        return productMin <= requestedMax && productMax >= requestedMin;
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
