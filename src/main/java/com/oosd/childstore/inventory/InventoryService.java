package com.oosd.childstore.inventory;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.exception.InsufficientStockException;
import com.oosd.childstore.exception.InvalidImportQuantityException;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.exception.ProductDiscontinuedException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * Lớp nghiệp vụ tra cứu và khóa kiểm tra tồn kho.
 */
@Service
public class InventoryService {

    private final UniqueInventoryItemRepository inventoryRepository;
    private ToyCatalogRepository catalogRepository;
    private StockImportRepository stockImportRepository;

    public InventoryService(UniqueInventoryItemRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Tạo dịch vụ với kho tồn kho, kho catalog và kho phiếu nhập.
     *
     * @param inventoryRepository kho tồn kho
     * @param catalogRepository kho catalog
     * @param stockImportRepository kho phiếu nhập
     */
    @Autowired
    public InventoryService(
            UniqueInventoryItemRepository inventoryRepository,
            ToyCatalogRepository catalogRepository,
            StockImportRepository stockImportRepository) {
        this.inventoryRepository = inventoryRepository;
        this.catalogRepository = catalogRepository;
        this.stockImportRepository = stockImportRepository;
    }

    /**
     * Khóa tồn kho theo thứ tự mã sản phẩm và kiểm tra trạng thái, số lượng.
     *
     * @param requested số lượng yêu cầu theo từng sản phẩm
     * @return danh sách dòng tồn kho đã khóa
     */
    @Transactional(noRollbackFor = {
            InsufficientStockException.class,
            ProductDiscontinuedException.class
    })
    public List<UniqueInventoryItem> lockAndCheckStock(
            Map<Product.ProductIdentifier, Integer> requested) {
        if (requested == null || requested.isEmpty()) {
            return List.of();
        }

        Map<Product.ProductIdentifier, Integer> normalized = new LinkedHashMap<>();
        requested.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().toString()))
                .forEach(entry -> normalized.put(entry.getKey(), entry.getValue()));

        Collection<Product.ProductIdentifier> productIds = normalized.keySet();
        List<UniqueInventoryItem> locked =
                inventoryRepository.lockByProductIds(productIds);

        Map<Product.ProductIdentifier, UniqueInventoryItem> byProduct = new LinkedHashMap<>();
        for (UniqueInventoryItem item : locked) {
            byProduct.put(item.getProduct().getId(), item);
        }

        List<UniqueInventoryItem> result = new ArrayList<>();
        for (Map.Entry<Product.ProductIdentifier, Integer> entry : normalized.entrySet()) {
            UniqueInventoryItem item = byProduct.get(entry.getKey());
            if (item == null) {
                throw new InsufficientStockException(
                        entry.getKey().toString(), 0, entry.getValue());
            }
            if (!(item.getProduct() instanceof ToyProduct product)) {
                throw new InsufficientStockException(
                        item.getProduct().getName(), 0, entry.getValue());
            }
            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new ProductDiscontinuedException(product.getSku());
            }

            int requestedQuantity = entry.getValue();
            if (requestedQuantity < 1) {
                throw new InsufficientStockException(
                        product.getSku(), getQuantity(item), requestedQuantity);
            }
            int availableQuantity = getQuantity(item);
            if (availableQuantity < requestedQuantity) {
                throw new InsufficientStockException(
                        product.getSku(), availableQuantity, requestedQuantity);
            }
            result.add(item);
        }
        return result;
    }

    /**
     * Trả về số lượng tồn dạng số nguyên.
     *
     * @param item dòng tồn kho
     * @return số lượng tồn
     */
    public int getQuantity(UniqueInventoryItem item) {
        return item.getQuantity().getAmount().intValue();
    }

    /**
     * Lấy danh sách tồn kho để hiển thị trong trang quản lý kho.
     *
     * @return dữ liệu tồn kho
     */
    @Transactional(readOnly = true)
    public List<InventoryItemView> getInventoryItems() {
        List<InventoryItemView> result = new ArrayList<>();
        for (UniqueInventoryItem item : inventoryRepository.findAll()) {
            if (!(item.getProduct() instanceof ToyProduct product)) {
                continue;
            }
            int quantity = getQuantity(item);
            StockStatus stockStatus = toStockStatus(
                    product.getStatus(),
                    quantity,
                    product.getLowStockThreshold());
            result.add(new InventoryItemView(
                    product.getId(),
                    product.getSku(),
                    product.getName(),
                    product.getCategory(),
                    product.getStatus(),
                    quantity,
                    product.getLowStockThreshold(),
                    stockStatus));
        }
        result.sort(Comparator.comparing(InventoryItemView::sku));
        return result;
    }

    /**
     * Tính nhãn tình trạng tồn kho.
     *
     * @param status trạng thái kinh doanh
     * @param quantity số lượng tồn
     * @param threshold ngưỡng cảnh báo
     * @return tình trạng tồn kho
     */
    public StockStatus toStockStatus(
            ProductStatus status,
            int quantity,
            int threshold) {
        if (status == ProductStatus.DISCONTINUED) {
            return StockStatus.IN_STOCK;
        }
        if (quantity <= 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (quantity <= threshold) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.IN_STOCK;
    }

    /**
     * Nhập thêm hàng và lưu phiếu nhập trong cùng một transaction.
     *
     * @param productId mã sản phẩm
     * @param quantity số lượng nhập
     * @param note ghi chú
     * @param performedBy tài khoản thực hiện
     * @return phiếu nhập đã tạo
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public StockImportRecord importStock(
            Product.ProductIdentifier productId,
            int quantity,
            String note,
            String performedBy) {
        if (quantity < 1) {
            throw new InvalidImportQuantityException();
        }
        if (catalogRepository == null || stockImportRepository == null) {
            throw new IllegalStateException(
                    "Dịch vụ nhập kho chưa được cấu hình đầy đủ catalog và phiếu nhập");
        }

        ToyProduct product = catalogRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy sản phẩm"));
        UniqueInventoryItem item = inventoryRepository.findByProductIdentifier(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy dòng tồn kho"));

        item.increaseQuantity(Quantity.of(quantity));
        inventoryRepository.save(item);

        String importCode = "IMP-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase();
        StockImportRecord record = new StockImportRecord(
                importCode,
                product,
                performedBy == null || performedBy.isBlank()
                        ? "unknown"
                        : performedBy,
                quantity,
                note);
        return stockImportRepository.save(record);
    }

    /**
     * Lấy lịch sử phiếu nhập mới nhất trước.
     *
     * @return danh sách phiếu nhập
     */
    @Transactional(readOnly = true)
    public List<StockImportRecord> getImportHistory() {
        if (stockImportRepository == null) {
            return List.of();
        }
        return stockImportRepository.findAllByOrderByImportedAtDesc();
    }

    /**
     * Lấy cảnh báo tồn kho sắp hết hoặc hết hàng.
     *
     * @return danh sách cảnh báo, hết hàng xếp trước
     */
    @Transactional(readOnly = true)
    public List<LowStockAlert> getLowStockAlerts() {
        List<LowStockAlert> alerts = new ArrayList<>();
        for (UniqueInventoryItem item : inventoryRepository.findAll()) {
            if (!(item.getProduct() instanceof ToyProduct product)
                    || product.getStatus() != ProductStatus.ACTIVE) {
                continue;
            }
            int quantity = getQuantity(item);
            if (quantity <= product.getLowStockThreshold()) {
                AlertSeverity severity = quantity <= 0
                        ? AlertSeverity.OUT_OF_STOCK
                        : AlertSeverity.LOW_STOCK;
                alerts.add(new LowStockAlert(
                        product.getId(),
                        product.getSku(),
                        product.getName(),
                        product.getCategory(),
                        quantity,
                        product.getLowStockThreshold(),
                        severity));
            }
        }
        alerts.sort(Comparator
                .comparing(LowStockAlert::severity)
                .thenComparing(LowStockAlert::sku));
        return alerts;
    }
}
