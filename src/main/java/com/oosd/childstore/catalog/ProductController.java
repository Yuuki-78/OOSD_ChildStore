package com.oosd.childstore.catalog;

import com.oosd.childstore.exception.DuplicateSkuException;
import com.oosd.childstore.exception.InvalidProductException;
import com.oosd.childstore.exception.ProductNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.salespointframework.catalog.Product;

/**
 * Controller quản trị danh mục sản phẩm dành cho quản lý cửa hàng.
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final ToyCatalogRepository catalogRepository;

    public ProductController(
            ProductService productService,
            ToyCatalogRepository catalogRepository) {
        this.productService = productService;
        this.catalogRepository = catalogRepository;
    }

    /**
     * Hiển thị danh sách sản phẩm để quản lý.
     *
     * @param model dữ liệu cho view
     * @return tên template
     */
    @GetMapping
    public String manage(Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", ToyCategory.values());
        model.addAttribute("statuses", ProductStatus.values());
        return "catalog/manage";
    }

    /**
     * Hiển thị biểu mẫu thêm sản phẩm.
     *
     * @param model dữ liệu cho view
     * @return tên template
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        if (!model.containsAttribute("productForm")) {
            model.addAttribute("productForm", new ProductForm());
        }
        model.addAttribute("categories", ToyCategory.values());
        model.addAttribute("formTitle", "Thêm sản phẩm mới");
        return "catalog/form";
    }

    /**
     * Hiển thị biểu mẫu cập nhật sản phẩm.
     *
     * @param id mã sản phẩm Salespoint
     * @param model dữ liệu cho view
     * @return tên template
     */
    @GetMapping("/{id}/edit")
    public String editForm(
            @PathVariable("id") Product.ProductIdentifier id,
            Model model) {
        ToyProduct product = catalogRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);

        if (!model.containsAttribute("productForm")) {
            ProductForm form = new ProductForm();
            form.setSku(product.getSku());
            form.setName(product.getName());
            form.setPriceVnd(product.getPriceVnd());
            form.setCategory(product.getCategory());
            form.setBrand(product.getBrand());
            form.setMinAge(product.getMinAge());
            form.setMaxAge(product.getMaxAge());
            form.setLowStockThreshold(product.getLowStockThreshold());
            form.setMaterial(product.getMaterial());
            form.setSafetyWarning(product.getSafetyWarning());
            form.setDescription(product.getDescription());
            model.addAttribute("productForm", form);
        }
        model.addAttribute("productId", id);
        model.addAttribute("categories", ToyCategory.values());
        model.addAttribute("formTitle", "Cập nhật sản phẩm");
        return "catalog/form";
    }

    /**
     * Lưu sản phẩm mới theo mô hình Post/Redirect/Get.
     *
     * @param form dữ liệu biểu mẫu
     * @param bindingResult kết quả kiểm tra
     * @param model dữ liệu view
     * @param response phản hồi HTTP
     * @return tên view hoặc redirect
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("productForm") ProductForm form,
            BindingResult bindingResult,
            Model model,
            HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("categories", ToyCategory.values());
            model.addAttribute("formTitle", "Thêm sản phẩm mới");
            return "catalog/form";
        }

        try {
            productService.createProduct(form);
            return "redirect:/products";
        } catch (DuplicateSkuException | InvalidProductException exception) {
            bindingResult.reject("product.invalid", exception.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("categories", ToyCategory.values());
            model.addAttribute("formTitle", "Thêm sản phẩm mới");
            return "catalog/form";
        }
    }

    /**
     * Cập nhật sản phẩm theo mã định danh.
     *
     * @param id mã sản phẩm
     * @param form dữ liệu mới
     * @param bindingResult kết quả kiểm tra
     * @param model dữ liệu view
     * @param response phản hồi HTTP
     * @return tên view hoặc redirect
     */
    @PostMapping("/{id}")
    public String update(
            @PathVariable("id") Product.ProductIdentifier id,
            @Valid @ModelAttribute("productForm") ProductForm form,
            BindingResult bindingResult,
            Model model,
            HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("productId", id);
            model.addAttribute("categories", ToyCategory.values());
            model.addAttribute("formTitle", "Cập nhật sản phẩm");
            return "catalog/form";
        }

        try {
            productService.updateProduct(id, form);
            return "redirect:/products";
        } catch (DuplicateSkuException | InvalidProductException exception) {
            bindingResult.reject("product.invalid", exception.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("productId", id);
            model.addAttribute("categories", ToyCategory.values());
            model.addAttribute("formTitle", "Cập nhật sản phẩm");
            return "catalog/form";
        }
    }

    /**
     * Ngừng kinh doanh sản phẩm.
     *
     * @param id mã sản phẩm
     * @return redirect về trang quản lý
     */
    @PostMapping("/{id}/discontinue")
    public String discontinue(@PathVariable("id") Product.ProductIdentifier id) {
        productService.discontinueProduct(id);
        return "redirect:/products";
    }

    /**
     * Kích hoạt lại sản phẩm.
     *
     * @param id mã sản phẩm
     * @return redirect về trang quản lý
     */
    @PostMapping("/{id}/reactivate")
    public String reactivate(@PathVariable("id") Product.ProductIdentifier id) {
        productService.reactivateProduct(id);
        return "redirect:/products";
    }
}
