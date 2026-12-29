package com.oosd.childstore.catalog;

import com.oosd.childstore.exception.InvalidAgeFilterException;
import com.oosd.childstore.exception.ProductNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.salespointframework.catalog.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller xem danh mục công khai dành cho nhân viên và quản lý.
 */
@Controller
@RequestMapping("/catalog")
public class CatalogController {

    private final ProductService productService;
    private final ToyCatalogRepository catalogRepository;

    public CatalogController(
            ProductService productService,
            ToyCatalogRepository catalogRepository) {
        this.productService = productService;
        this.catalogRepository = catalogRepository;
    }

    /**
     * Hiển thị danh sách sản phẩm đang kinh doanh theo bộ lọc.
     *
     * @param filter tiêu chí lọc
     * @param model dữ liệu cho view
     * @param response phản hồi HTTP
     * @return tên template
     */
    @GetMapping
    public String list(
            @ModelAttribute("filter") ToyFilter filter,
            Model model,
            HttpServletResponse response) {
        try {
            List<ToyProduct> products = productService.searchActiveProducts(filter);
            List<CatalogProductView> views =
                    products.stream().map(productService::toCatalogView).toList();
            model.addAttribute("products", views);
        } catch (InvalidAgeFilterException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("filterError", exception.getMessage());
            model.addAttribute("products", List.of());
        }
        model.addAttribute("categories", ToyCategory.values());
        model.addAttribute("brands", catalogRepository.findAll().stream()
                .map(ToyProduct::getBrand)
                .distinct()
                .sorted()
                .toList());
        return "catalog/list";
    }

    /**
     * Hiển thị chi tiết một sản phẩm đang kinh doanh.
     *
     * @param id mã sản phẩm
     * @param model dữ liệu cho view
     * @return tên template
     */
    @GetMapping("/{id}")
    public String detail(
            @PathVariable("id") Product.ProductIdentifier id,
            Model model) {
        ToyProduct product = catalogRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);
        if (!product.isActive()) {
            throw new ProductNotFoundException();
        }
        model.addAttribute("product", productService.toCatalogView(product));
        return "catalog/detail";
    }
}
