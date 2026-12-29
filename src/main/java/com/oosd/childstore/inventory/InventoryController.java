package com.oosd.childstore.inventory;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Controller xem tồn kho và các thao tác nhập hàng/cảnh báo.
 */
@Controller
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;
    private final ToyCatalogRepository catalogRepository;

    public InventoryController(
            InventoryService inventoryService,
            ToyCatalogRepository catalogRepository) {
        this.inventoryService = inventoryService;
        this.catalogRepository = catalogRepository;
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

    /**
     * Hiển thị biểu mẫu nhập thêm hàng.
     *
     * @param productId mã sản phẩm được chọn sẵn
     * @param model dữ liệu view
     * @return tên template
     */
    @GetMapping("/import")
    @PreAuthorize("hasRole('MANAGER')")
    public String importForm(
            @RequestParam(value = "productId", required = false)
            org.salespointframework.catalog.Product.ProductIdentifier productId,
            Model model) {
        if (!model.containsAttribute("stockImportForm")) {
            StockImportForm form = new StockImportForm();
            form.setProductId(productId);
            model.addAttribute("stockImportForm", form);
        }
        model.addAttribute("products", catalogRepository.findAll());
        return "inventory/import";
    }

    /**
     * Lưu phiếu nhập hàng theo mô hình Post/Redirect/Get.
     *
     * @param form dữ liệu nhập
     * @param bindingResult kết quả validate
     * @param authentication người thực hiện
     * @param model dữ liệu view
     * @param response phản hồi HTTP
     * @return tên view hoặc redirect
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('MANAGER')")
    public String importStock(
            @Valid @ModelAttribute("stockImportForm") StockImportForm form,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("products", catalogRepository.findAll());
            return "inventory/import";
        }

        try {
            inventoryService.importStock(
                    form.getProductId(),
                    form.getQuantity(),
                    form.getNote(),
                    authentication == null ? "unknown" : authentication.getName());
            return "redirect:/inventory";
        } catch (RuntimeException exception) {
            bindingResult.reject("import.invalid", exception.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("products", catalogRepository.findAll());
            return "inventory/import";
        }
    }

    /**
     * Hiển thị lịch sử nhập kho mới nhất trước.
     *
     * @param model dữ liệu view
     * @return tên template
     */
    @GetMapping("/imports")
    @PreAuthorize("hasRole('MANAGER')")
    public String importHistory(Model model) {
        model.addAttribute("imports", inventoryService.getImportHistory());
        return "inventory/imports";
    }

    /**
     * Hiển thị cảnh báo tồn kho sắp hết hoặc hết hàng.
     *
     * @param model dữ liệu view
     * @return tên template
     */
    @GetMapping("/alerts")
    @PreAuthorize("hasRole('MANAGER')")
    public String alerts(Model model) {
        model.addAttribute("alerts", inventoryService.getLowStockAlerts());
        return "inventory/alerts";
    }
}
