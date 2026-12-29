package com.oosd.childstore.inventory;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Cung cấp badge cảnh báo tồn kho cho toàn bộ giao diện.
 */
@ControllerAdvice
public class GlobalViewModelAdvice {

    private final InventoryService inventoryService;

    public GlobalViewModelAdvice(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Trả về số lượng cảnh báo tồn kho đang cần xử lý.
     *
     * @return số cảnh báo
     */
    @ModelAttribute("lowStockAlertCount")
    public int lowStockAlertCount() {
        return inventoryService.getLowStockAlerts().size();
    }
}
