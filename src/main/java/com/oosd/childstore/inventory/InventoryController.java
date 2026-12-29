package com.oosd.childstore.inventory;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller xem tồn kho và các thao tác nhập hàng/cảnh báo.
 */
@Controller
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Hiển thị danh sách tồn kho cho nhân viên và quản lý.
     *
     * @param model dữ liệu view
     * @param authentication thông tin xác thực hiện tại
     * @return tên template
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','STAFF')")
    public String list(Model model, Authentication authentication) {
        model.addAttribute("items", inventoryService.getInventoryItems());
        model.addAttribute(
                "isManager",
                authentication != null
                        && authentication.getAuthorities().stream()
                        .anyMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER")));
        return "inventory/list";
    }
}
