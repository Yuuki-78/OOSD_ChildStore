package com.oosd.childstore.inventory;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.exception.InsufficientStockException;
import com.oosd.childstore.exception.ProductDiscontinuedException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lớp nghiệp vụ tra cứu và khóa kiểm tra tồn kho.
 */
@Service
public class InventoryService {

    private final UniqueInventoryItemRepository inventoryRepository;

    public InventoryService(UniqueInventoryItemRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Khóa tồn kho theo thứ tự mã sản phẩm và kiểm tra trạng thái, số lượng.
     *
     * @param requested số lượng yêu cầu theo từng sản phẩm
     * @return danh sách dòng tồn kho đã khóa
     */
    @Transactional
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
}
