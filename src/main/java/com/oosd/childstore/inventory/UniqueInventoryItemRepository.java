package com.oosd.childstore.inventory;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Kho dữ liệu tồn kho duy nhất cho từng sản phẩm.
 */
public interface UniqueInventoryItemRepository extends UniqueInventory<UniqueInventoryItem> {

    /**
     * Khóa các dòng tồn kho theo thứ tự mã sản phẩm để tránh deadlock.
     *
     * @param productIds danh sách mã sản phẩm
     * @return danh sách dòng tồn kho đã khóa
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select item
            from UniqueInventoryItem item
            where item.product.id in :productIds
            order by item.product.id
            """)
    List<UniqueInventoryItem> lockByProductIds(
            @Param("productIds") Collection<Product.ProductIdentifier> productIds);
}
