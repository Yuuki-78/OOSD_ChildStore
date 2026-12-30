package com.oosd.childstore.inventory;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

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

    @ModelAttribute("cartItemCount")
    public int cartItemCount(HttpSession session) {
        Object existing = session.getAttribute("CHILDSTORE_CART");
        if (!(existing instanceof Map<?, ?> cart)) {
            return 0;
        }
        int count = 0;
        for (Object value : cart.values()) {
            if (value instanceof Integer quantity && quantity > 0) {
                count += quantity;
            }
        }
        return count;
    }

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
